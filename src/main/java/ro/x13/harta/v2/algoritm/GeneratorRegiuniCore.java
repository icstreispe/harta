package ro.x13.harta.v2.algoritm;

import ro.x13.harta.v2.model.DateHarta;
import ro.x13.harta.v2.model.HartaRegiuni;
import ro.x13.harta.v2.model.NodDijkstra;
import ro.x13.harta.v2.model.VizualizatorHarta;

import java.awt.Point;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;

public class GeneratorRegiuniCore {

    public static final String ETAPA_UMPLERE = "Umplere initiala";
    public static final String ETAPA_ECHILIBRARE = "Echilibrare arii";

    private static final int[] DY = {-1, 1, 0, 0, -1, -1, 1, 1};
    private static final int[] DX = {0, 0, -1, 1, -1, 1, -1, 1};
    private static final double[] DIST_DIR = {1.0, 1.0, 1.0, 1.0, 1.414, 1.414, 1.414, 1.414};

    private static final int CADENTA_PIXELI_FAZA_1 = 500;
    private static final int CADENTA_PIXELI_FAZA_2 = 3000;

    private final DateHarta date;
    private final double tintaPixeli;
    private final double[][] centre;
    private final double[] greutati;
    private final double[] costPornire;
    private final int[][] zonaInterzisa;
    private final double[][][] penalizareProximitate;

    public GeneratorRegiuniCore(DateHarta date) {
        this.date = date;
        int n = date.getNumarOrase();
        int h = date.getInaltime();
        int w = date.getLatime();

        this.tintaPixeli = (double) date.numaraPixeliTara() / n;
        this.centre = new double[n][2];
        this.greutati = new double[n];
        this.costPornire = new double[n];
        this.zonaInterzisa = new int[h][w];
        this.penalizareProximitate = new double[n][h][w];

        initializeazaParametriOrase();
        precalculeazaRestrictiiProximitate();
    }

    public HartaRegiuni genereaza(int iteratii, int razaNetezire, VizualizatorHarta vizualizator) {
        HartaRegiuni hartaCurenta = new HartaRegiuni(date);

        for (int pas = 0; pas < iteratii; pas++) {
            hartaCurenta = executaPasDijkstra(hartaCurenta, vizualizator, pas, iteratii);
            ajusteazaCentreSiGreutati(hartaCurenta, pas);

            if (vizualizator != null) {
                vizualizator.laActualizareHarta(hartaCurenta.copiaza(), pas + 1, iteratii, ETAPA_ECHILIBRARE);
            }
        }
        return NetezireGaussian.aplica(hartaCurenta, razaNetezire);
    }

    private HartaRegiuni executaPasDijkstra(HartaRegiuni hartaAnterioara, VizualizatorHarta vizualizator,
                                            int pasCurent, int totalIteratii) {
        // La pasul 0 pornim cu harta goală (Faza 1); la pașii următori păstrăm culorile vechi (Faza 2)
        HartaRegiuni hartaLucru = (pasCurent == 0) ? new HartaRegiuni(date) : hartaAnterioara.copiaza();

        double[][] costMinim = new double[date.getInaltime()][date.getLatime()];
        for (int y = 0; y < date.getInaltime(); y++) {
            Arrays.fill(costMinim[y], Double.POSITIVE_INFINITY);
        }

        PriorityQueue<NodDijkstra> coada = initializeazaCoadaStart(hartaLucru, costMinim);
        expandeazaRegiuni(coada, hartaLucru, costMinim, vizualizator, pasCurent, totalIteratii);
        return hartaLucru;
    }

    private void expandeazaRegiuni(PriorityQueue<NodDijkstra> pq, HartaRegiuni hartaLucru,
                                   double[][] costMinim, VizualizatorHarta vizualizator, int pasCurent, int totalIteratii) {
        boolean esteFaza1 = (pasCurent == 0);
        int cadenta = esteFaza1 ? CADENTA_PIXELI_FAZA_1 : CADENTA_PIXELI_FAZA_2;
        String etapa = esteFaza1 ? ETAPA_UMPLERE : ETAPA_ECHILIBRARE;

        int pixeliProcesati = 0;
        while (!pq.isEmpty()) {
            NodDijkstra curent = pq.poll();
            if (curent.getCost() > costMinim[curent.getY()][curent.getX()]) continue;

            for (int d = 0; d < 8; d++) {
                evalueazaVecin(pq, hartaLucru, costMinim, curent, d);
            }

            pixeliProcesati++;
            if (vizualizator != null && pixeliProcesati % cadenta == 0) {
                vizualizator.laActualizareHarta(hartaLucru.copiaza(), pasCurent + 1, totalIteratii, etapa);
            }
        }
    }

    private void initializeazaParametriOrase() {
        List<Point> orase = date.getOrase();
        for (int i = 0; i < orase.size(); i++) {
            centre[i][0] = orase.get(i).x;
            centre[i][1] = orase.get(i).y;
            greutati[i] = 1.0;
            costPornire[i] = 0.0;
        }
    }

    private void precalculeazaRestrictiiProximitate() {
        List<Point> orase = date.getOrase();
        for (int i = 0; i < orase.size(); i++) {
            int ox = orase.get(i).x, oy = orase.get(i).y;
            for (int y = 0; y < date.getInaltime(); y++) {
                for (int x = 0; x < date.getLatime(); x++) {
                    if (!date.esteInTara(x, y)) continue;
                    double dist = Math.hypot(x - ox, y - oy);
                    if (dist <= 7.0) zonaInterzisa[y][x] = i + 1;
                    if (dist <= 20.0) aplicaPenalizareVecini(i, x, y, (20.0 - dist) * 1.8);
                }
            }
        }
    }

    private void aplicaPenalizareVecini(int indexOrasCurent, int x, int y, double penalizare) {
        for (int j = 0; j < date.getNumarOrase(); j++) {
            if (indexOrasCurent != j) penalizareProximitate[j][y][x] += penalizare;
        }
    }

    private PriorityQueue<NodDijkstra> initializeazaCoadaStart(HartaRegiuni harta, double[][] costMinim) {
        PriorityQueue<NodDijkstra> pq = new PriorityQueue<>();
        List<Point> orase = date.getOrase();

        for (int i = 0; i < orase.size(); i++) {
            int idReg = i + 1;
            int ox = orase.get(i).x, oy = orase.get(i).y;
            int cx = (int) Math.round(centre[i][0]), cy = (int) Math.round(centre[i][1]);
            if (!date.esteInTara(cx, cy)) { cx = ox; cy = oy; }

            adaugaPunctStart(pq, harta, costMinim, cx, cy, i, idReg);
            adaugaPunctStart(pq, harta, costMinim, ox, oy, i, idReg);
        }
        return pq;
    }

    private void adaugaPunctStart(PriorityQueue<NodDijkstra> pq, HartaRegiuni harta, double[][] costMinim, int x, int y, int idx, int idReg) {
        if (zonaInterzisa[y][x] != 0 && zonaInterzisa[y][x] != idReg) return;
        if (costPornire[idx] < costMinim[y][x]) {
            costMinim[y][x] = costPornire[idx];
            harta.seteazaRegiune(x, y, idReg);
            pq.add(new NodDijkstra(costPornire[idx], y, x, idx));
        }
    }

    private void evalueazaVecin(PriorityQueue<NodDijkstra> pq, HartaRegiuni harta, double[][] costMinim, NodDijkstra curent, int dir) {
        int nx = curent.getX() + DX[dir];
        int ny = curent.getY() + DY[dir];
        int idx = curent.getIndexOras();
        int idReg = idx + 1;

        if (!date.esteInTara(nx, ny)) return;
        if (zonaInterzisa[ny][nx] != 0 && zonaInterzisa[ny][nx] != idReg) return;

        double distCentru = Math.hypot(nx - centre[idx][0], ny - centre[idx][1]);
        double nouCost = curent.getCost() + (DIST_DIR[dir] * greutati[idx]) + (0.011 * distCentru) + penalizareProximitate[idx][ny][nx];

        if (nouCost < costMinim[ny][nx]) {
            costMinim[ny][nx] = nouCost;
            harta.seteazaRegiune(nx, ny, idReg);
            pq.add(new NodDijkstra(nouCost, ny, nx, idx));
        }
    }

    private void ajusteazaCentreSiGreutati(HartaRegiuni harta, int pas) {
        int n = date.getNumarOrase();
        double[] arii = new double[n], sumX = new double[n], sumY = new double[n];
        calculeazaAriiSiSume(harta, arii, sumX, sumY);

        double factorBlandete = Math.min(1.0, (pas + 1) / 8.0);
        double sumaGreutati = 0;
        for (int i = 0; i < n; i++) {
            actualizeazaCentruOras(i, arii[i], sumX[i], sumY[i], factorBlandete);
            double raport = Math.max(arii[i], 1.0) / tintaPixeli;
            greutati[i] *= Math.pow(raport, 0.3 * factorBlandete);
            sumaGreutati += greutati[i];
        }
        normalizeazaGreutatiSiCosturi(arii, sumaGreutati / n, factorBlandete);
    }

    private void calculeazaAriiSiSume(HartaRegiuni harta, double[] arii, double[] sumX, double[] sumY) {
        for (int y = 0; y < date.getInaltime(); y++) {
            for (int x = 0; x < date.getLatime(); x++) {
                int reg = harta.getIdRegiune(x, y);
                if (reg > 0) {
                    arii[reg - 1]++;
                    sumX[reg - 1] += x;
                    sumY[reg - 1] += y;
                }
            }
        }
    }

    private void actualizeazaCentruOras(int i, double arie, double sx, double sy, double factorBlandete) {
        if (arie > 0) {
            Point oras = date.getOrase().get(i);
            double tintaX = 0.40 * oras.x + 0.60 * (sx / arie);
            double tintaY = 0.40 * oras.y + 0.60 * (sy / arie);
            centre[i][0] += (tintaX - centre[i][0]) * (0.45 * factorBlandete);
            centre[i][1] += (tintaY - centre[i][1]) * (0.45 * factorBlandete);
        }
    }

    private void normalizeazaGreutatiSiCosturi(double[] arii, double mediaGreutati, double factorBlandete) {
        double minCost = Double.POSITIVE_INFINITY;
        for (int i = 0; i < date.getNumarOrase(); i++) {
            greutati[i] = Math.max(0.25, Math.min(2.8, greutati[i] / mediaGreutati));
            costPornire[i] += ((arii[i] - tintaPixeli) / tintaPixeli) * (3.0 * factorBlandete);
            if (costPornire[i] < minCost) minCost = costPornire[i];
        }
        for (int i = 0; i < date.getNumarOrase(); i++) {
            costPornire[i] = Math.max(0.0, Math.min(50.0, costPornire[i] - minCost));
        }
    }
}
