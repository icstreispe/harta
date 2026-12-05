package ro.x13.harta.v1.ro2;

import ro.x13.harta.v1.NodDijkstra;

import java.awt.*;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;
import java.util.function.Consumer;

public class Algoritm {

    // 2. ALGORITMUL DE RELAXARE ȘI EXPANSIUNE (DIJKSTRA MULTI-SURSĂ)
    public static int[][] genereazaRegiuniFinisate(int[][] hartaTara,
            List<Point> orase, int iteratiiRelaxare, int razaNetezire, Consumer<int[][]> laFiecarePas) {
        int inaltime = hartaTara.length;
        int latime = hartaTara[0].length;
        int numOrase = orase.size();

        int numPixeli = getNumPixeli(hartaTara, inaltime, latime);
        double tintaPixeli = (double) numPixeli / numOrase;

        double[][] centre = new double[numOrase][2];
        double[] greutati = new double[numOrase];
        double[] costPornire = new double[numOrase];
        for (int i = 0; i < numOrase; i++) {
            centre[i][0] = orase.get(i).x;
            centre[i][1] = orase.get(i).y;
            greutati[i] = 1.0;
            costPornire[i] = 0.0;
        }

        int[][] zonaInterzisa = new int[inaltime][latime];
        double[][][] penalizareProximitate = new double[numOrase][inaltime][latime];

        for (int i = 0; i < numOrase; i++) {
            int ox = orase.get(i).x;
            int oy = orase.get(i).y;

            for (int y = 0; y < inaltime; y++) {
                for (int x = 0; x < latime; x++) {
                    if (hartaTara[y][x] == 1) {
                        double dist = Math.hypot(x - ox, y - oy);
                        if (dist <= 7.0) {
                            zonaInterzisa[y][x] = i + 1;
                        }
                        if (dist <= 20.0) {
                            double pen = (20.0 - dist) * 1.8;
                            for (int j = 0; j < numOrase; j++) {
                                if (i != j) {
                                    penalizareProximitate[j][y][x] += pen;
                                }
                            }
                        }
                    }
                }
            }
        }

        int[] dy = {-1, 1, 0, 0, -1, -1, 1, 1};
        int[] dx = {0, 0, -1, 1, -1, 1, -1, 1};
        double[] distDir = {1.0, 1.0, 1.0, 1.0, 1.414, 1.414, 1.414, 1.414};

        int[][] regiuni = new int[inaltime][latime];
        double[][] costMinim = new double[inaltime][latime];

        for (int pas = 0; pas < iteratiiRelaxare; pas++) {
            for (int y = 0; y < inaltime; y++) {
                Arrays.fill(regiuni[y], 0);
                Arrays.fill(costMinim[y], Double.POSITIVE_INFINITY);
            }

            PriorityQueue<NodDijkstra> pq = new PriorityQueue<>();

            for (int i = 0; i < numOrase; i++) {
                int idReg = i + 1;
                int cx = (int) Math.round(centre[i][0]);
                int cy = (int) Math.round(centre[i][1]);
                int ox = orase.get(i).x;
                int oy = orase.get(i).y;

                if (!(cy >= 0 && cy < inaltime && cx >= 0 && cx < latime && hartaTara[cy][cx] == 1)) {
                    cx = ox;
                    cy = oy;
                }

                double costStart = costPornire[i];

                if (zonaInterzisa[cy][cx] == 0 || zonaInterzisa[cy][cx] == idReg) {
                    costMinim[cy][cx] = costStart;
                    regiuni[cy][cx] = idReg;
                    pq.add(new NodDijkstra(costStart, cy, cx, i));
                }

                if (costStart < costMinim[oy][ox]) {
                    costMinim[oy][ox] = costStart;
                    regiuni[oy][ox] = idReg;
                    pq.add(new NodDijkstra(costStart, oy, ox, i));
                }
            }

            while (!pq.isEmpty()) {
                NodDijkstra curent = pq.poll();
                if (curent.cost > costMinim[curent.y][curent.x]) continue;

                double centruX = centre[curent.idx][0];
                double centruY = centre[curent.idx][1];
                double viteza = greutati[curent.idx];
                int idRegiune = curent.idx + 1;

                for (int d = 0; d < 8; d++) {
                    int ny = curent.y + dy[d];
                    int nx = curent.x + dx[d];

                    if (ny >= 0 && ny < inaltime && nx >= 0 && nx < latime && hartaTara[ny][nx] == 1) {
                        int interzis = zonaInterzisa[ny][nx];
                        if (interzis != 0 && interzis != idRegiune) continue;

                        double penalizareOras = penalizareProximitate[curent.idx][ny][nx];
                        double distCentru = Math.hypot(nx - centruX, ny - centruY);

                        double nouCost = curent.cost + (distDir[d] * viteza) + (0.011 * distCentru) + penalizareOras;

                        if (nouCost < costMinim[ny][nx]) {
                            costMinim[ny][nx] = nouCost;
                            regiuni[ny][nx] = idRegiune;
                            pq.add(new NodDijkstra(nouCost, ny, nx, curent.idx));
                        }
                    }
                }
            }

// Recalculare arii și centre de greutate
            double[] arii = new double[numOrase];
            double[] sumX = new double[numOrase];
            double[] sumY = new double[numOrase];
            for (int y = 0; y < inaltime; y++) {
                for (int x = 0; x < latime; x++) {
                    int reg = regiuni[y][x];
                    if (reg > 0) {
                        int idx = reg - 1;
                        arii[idx]++;
                        sumX[idx] += x;
                        sumY[idx] += y;
                    }
                }
            }
            double sumaGreutati = 0;
            for (int i = 0; i < numOrase; i++) {
                if (arii[i] > 0) {
                    double meanX = sumX[i] / arii[i];
                    double meanY = sumY[i] / arii[i];
                    centre[i][0] = 0.40 * orase.get(i).x + 0.60 * meanX;
                    centre[i][1] = 0.40 * orase.get(i).y + 0.60 * meanY;
                }
                double raport = Math.max(arii[i], 1.0) / tintaPixeli;
                greutati[i] = greutati[i] * Math.pow(raport, 0.4);
                sumaGreutati += greutati[i];
            }
            double mediaGreutati = sumaGreutati / numOrase;
            double minCostPornire = Double.POSITIVE_INFINITY;
            for (int i = 0; i < numOrase; i++) {
                greutati[i] = Math.max(0.25, Math.min(2.8, greutati[i] / mediaGreutati));
                double eroareRelativa = (arii[i] - tintaPixeli) / tintaPixeli;
                costPornire[i] += eroareRelativa * 4.5;
                if (costPornire[i] < minCostPornire) minCostPornire = costPornire[i];
            }
            for (int i = 0; i < numOrase; i++) {
                costPornire[i] = Math.max(0.0, Math.min(50.0, costPornire[i] - minCostPornire));
            }

            // Randăm la fiecare 100 de pași (poți ajusta numărul pentru viteza dorită)
            if (laFiecarePas != null && pas % 100 == 0) {
                laFiecarePas.accept(regiuni);
            }
        }
        return netezesteBland(regiuni, hartaTara, numOrase, orase, razaNetezire);
    }

    private static int getNumPixeli(int[][] hartaTara, int inaltime, int latime) {
        int numPixeli = 0;
        for (int y = 0; y < inaltime; y++) {
            for (int x = 0; x < latime; x++) {
                if (hartaTara[y][x] == 1) numPixeli++;
            }
        }
        return numPixeli;
    }

    // 3. NETEZIRE GAUSSIANĂ SEPARABILĂ 2D
    public static int[][] netezesteBland(int[][] regiuni, int[][] hartaTara, int numOrase, List<Point> orase, int raza) {
        int inaltime = regiuni.length;
        int latime = regiuni[0].length;
        double[] kernel = new double[raza];
        double sumKernel = 0;
        for (int i = 0; i < raza; i++) {
            double x = -2.0 + (4.0 * i) / (raza - 1);
            kernel[i] = Math.exp(-0.5 * x * x);
            sumKernel += kernel[i];
        }
        for (int i = 0; i < raza; i++) kernel[i] /= sumKernel;
        double[][] mascaTara = new double[inaltime][latime];
        for (int y = 0; y < inaltime; y++) {
            for (int x = 0; x < latime; x++) {
                mascaTara[y][x] = hartaTara[y][x];
            }
        }
        double[][] mascaTaraBlur = convolutie2D(mascaTara, kernel);
        double[][][] scoruri = new double[numOrase][inaltime][latime];
        for (int i = 0; i < numOrase; i++) {
            double[][] masca = new double[inaltime][latime];
            int idReg = i + 1;
            for (int y = 0; y < inaltime; y++) {
                for (int x = 0; x < latime; x++) {
                    if (regiuni[y][x] == idReg) masca[y][x] = 1.0;
                }
            }
            double[][] mascaBlur = convolutie2D(masca, kernel);
            for (int y = 0; y < inaltime; y++) {
                for (int x = 0; x < latime; x++) {
                    scoruri[i][y][x] = mascaBlur[y][x] / Math.max(mascaTaraBlur[y][x], 1e-5);
                }
            }
        }
        int[][] regiuniNoi = new int[inaltime][latime];
        for (int y = 0; y < inaltime; y++) {
            for (int x = 0; x < latime; x++) {
                if (hartaTara[y][x] == 0) {
                    regiuniNoi[y][x] = 0;
                    continue;
                }
                int bestReg = 1;
                double maxScor = -1;
                for (int i = 0; i < numOrase; i++) {
                    if (scoruri[i][y][x] > maxScor) {
                        maxScor = scoruri[i][y][x];
                        bestReg = i + 1;
                    }
                }
                regiuniNoi[y][x] = bestReg;
            }
        }
// Protejăm raza de 8px din jurul fiecărui oraș
        for (int i = 0; i < numOrase; i++) {
            int ox = orase.get(i).x;
            int oy = orase.get(i).y;
            for (int y = 0; y < inaltime; y++) {
                for (int x = 0; x < latime; x++) {
                    if (hartaTara[y][x] == 1 && ((x - ox) * (x - ox) + (y - oy) * (y - oy) <= 64)) {
                        regiuniNoi[y][x] = i + 1;
                    }
                }
            }
        }
        return regiuniNoi;
    }

    // --- FUNCȚII AJUTĂTOARE (CONVOLUȚIE, PARSER SVG, VIZUALIZARE) ---
    private static double[][] convolutie2D(double[][] img, double[] kernel) {
        int h = img.length;
        int w = img[0].length;
        int half = kernel.length / 2;
        double[][] temp = new double[h][w];
        double[][] out = new double[h][w];
// Orizontal
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                double sum = 0;
                for (int k = 0; k < kernel.length; k++) {
                    int nx = x + k - half;
                    if (nx >= 0 && nx < w) sum += img[y][nx] * kernel[k];
                }
                temp[y][x] = sum;
            }
        }
// Vertical
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                double sum = 0;
                for (int k = 0; k < kernel.length; k++) {
                    int ny = y + k - half;
                    if (ny >= 0 && ny < h) sum += temp[ny][x] * kernel[k];
                }
                out[y][x] = sum;
            }
        }
        return out;
    }

//    public static int[][] genereazaRegiuniFinisate(int[][] hartaTara, java.util.List<Point> orase, int iteratiiRelaxare, int razaNetezire) {
//        int inaltime = hartaTara.length;
//        int latime = hartaTara[0].length;
//        int numOrase = orase.size();
//        int numPixeli = 0;
//        for (int[] row : hartaTara) for (int val : row) if (val == 1) numPixeli++;
//        double tintaPixeli = (double) numPixeli / numOrase;
//        double[][] centre = new double[numOrase][2];
//        double[] greutati = new double[numOrase];
//        double[] costPornire = new double[numOrase];
//        for (int i = 0; i < numOrase; i++) {
//            centre[i][0] = orase.get(i).x;
//            centre[i][1] = orase.get(i).y;
//            greutati[i] = 1.0;
//            costPornire[i] = 0.0;
//        }
//        int[][] zonaInterzisa = new int[inaltime][latime];
//        double[][][] penalizareProximitate = new double[numOrase][inaltime][latime];
//        for (int i = 0; i < numOrase; i++) {
//            int ox = orase.get(i).x, oy = orase.get(i).y;
//            for (int y = 0; y < inaltime; y++) {
//                for (int x = 0; x < latime; x++) {
//                    if (hartaTara[y][x] == 1) {
//                        double dist = Math.hypot(x - ox, y - oy);
//                        if (dist <= 7.0) zonaInterzisa[y][x] = i + 1;
//                        if (dist <= 20.0) {
//                            double pen = (20.0 - dist) * 1.8;
//                            for (int j = 0; j < numOrase; j++) {
//                                if (i != j) penalizareProximitate[j][y][x] += pen;
//                            }
//                        }
//                    }
//                }
//            }
//        }
//        int[] dy = {-1, 1, 0, 0, -1, -1, 1, 1};
//        int[] dx = {0, 0, -1, 1, -1, 1, -1, 1};
//        double[] distDir = {1.0, 1.0, 1.0, 1.0, 1.414, 1.414, 1.414, 1.414};
//        int[][] regiuni = new int[inaltime][latime];
//        double[][] costMinim = new double[inaltime][latime];
//        for (int pas = 0; pas < iteratiiRelaxare; pas++) {
//            for (int y = 0; y < inaltime; y++) {
//                Arrays.fill(regiuni[y], 0);
//                Arrays.fill(costMinim[y], Double.POSITIVE_INFINITY);
//            }
//            PriorityQueue<NodDijkstra> pq = new PriorityQueue<>();
//            for (int i = 0; i < numOrase; i++) {
//                int idReg = i + 1;
//                int cx = (int) Math.round(centre[i][0]);
//                int cy = (int) Math.round(centre[i][1]);
//                int ox = orase.get(i).x, oy = orase.get(i).y;
//                if (!(cy >= 0 && cy < inaltime && cx >= 0 && cx < latime && hartaTara[cy][cx] == 1)) {
//                    cx = ox; cy = oy;
//                }
//                double costStart = costPornire[i];
//                if (zonaInterzisa[cy][cx] == 0 || zonaInterzisa[cy][cx] == idReg) {
//                    costMinim[cy][cx] = costStart;
//                    regiuni[cy][cx] = idReg;
//                    pq.add(new NodDijkstra(costStart, cy, cx, i));
//                }
//                if (costStart < costMinim[oy][ox]) {
//                    costMinim[oy][ox] = costStart;
//                    regiuni[oy][ox] = idReg;
//                    pq.add(new NodDijkstra(costStart, oy, ox, i));
//                }
//            }
//            while (!pq.isEmpty()) {
//                NodDijkstra curent = pq.poll();
//                if (curent.cost > costMinim[curent.y][curent.x]) continue;
//                double centruX = centre[curent.idx][0], centruY = centre[curent.idx][1];
//                double viteza = greutati[curent.idx];
//                int idRegiune = curent.idx + 1;
//                for (int d = 0; d < 8; d++) {
//                    int ny = curent.y + dy[d], nx = curent.x + dx[d];
//                    if (ny >= 0 && ny < inaltime && nx >= 0 && nx < latime && hartaTara[ny][nx] == 1) {
//                        int interzis = zonaInterzisa[ny][nx];
//                        if (interzis != 0 && interzis != idRegiune) continue;
//                        double penalizareOras = penalizareProximitate[curent.idx][ny][nx];
//                        double distCentru = Math.hypot(nx - centruX, ny - centruY);
//                        double nouCost = curent.cost + (distDir[d] * viteza) + (0.011 * distCentru) + penalizareOras;
//                        if (nouCost < costMinim[ny][nx]) {
//                            costMinim[ny][nx] = nouCost;
//                            regiuni[ny][nx] = idRegiune;
//                            pq.add(new NodDijkstra(nouCost, ny, nx, curent.idx));
//                        }
//                    }
//                }
//            }
//            double[] arii = new double[numOrase];
//            double[] sumX = new double[numOrase];
//            double[] sumY = new double[numOrase];
//            for (int y = 0; y < inaltime; y++) {
//                for (int x = 0; x < latime; x++) {
//                    int reg = regiuni[y][x];
//                    if (reg > 0) {
//                        arii[reg - 1]++;
//                        sumX[reg - 1] += x;
//                        sumY[reg - 1] += y;
//                    }
//                }
//            }
//            double sumaGreutati = 0;
//            for (int i = 0; i < numOrase; i++) {
//                if (arii[i] > 0) {
//                    centre[i][0] = 0.40 * orase.get(i).x + 0.60 * (sumX[i] / arii[i]);
//                    centre[i][1] = 0.40 * orase.get(i).y + 0.60 * (sumY[i] / arii[i]);
//                }
//                greutati[i] = greutati[i] * Math.pow(Math.max(arii[i], 1.0) / tintaPixeli, 0.4);
//                sumaGreutati += greutati[i];
//            }
//            double mediaGreutati = sumaGreutati / numOrase;
//            double minCostPornire = Double.POSITIVE_INFINITY;
//            for (int i = 0; i < numOrase; i++) {
//                greutati[i] = Math.max(0.25, Math.min(2.8, greutati[i] / mediaGreutati));
//                costPornire[i] += ((arii[i] - tintaPixeli) / tintaPixeli) * 4.5;
//                if (costPornire[i] < minCostPornire) minCostPornire = costPornire[i];
//            }
//            for (int i = 0; i < numOrase; i++) {
//                costPornire[i] = Math.max(0.0, Math.min(50.0, costPornire[i] - minCostPornire));
//            }
//        }
//        return netezesteBland(regiuni, hartaTara, numOrase, orase, razaNetezire);
//    }
//    public static int[][] netezesteBland(int[][] regiuni, int[][] hartaTara, int numOrase, List<Point> orase, int raza) {
//        int inaltime = regiuni.length, latime = regiuni[0].length;
//        double[] kernel = new double[raza];
//        double sumKernel = 0;
//        for (int i = 0; i < raza; i++) {
//            double x = -2.0 + (4.0 * i) / (raza - 1);
//            kernel[i] = Math.exp(-0.5 * x * x);
//            sumKernel += kernel[i];
//        }
//        for (int i = 0; i < raza; i++) kernel[i] /= sumKernel;
//        double[][] mascaTara = new double[inaltime][latime];
//        for (int y = 0; y < inaltime; y++)
//            for (int x = 0; x < latime; x++) mascaTara[y][x] = hartaTara[y][x];
//        double[][] mascaTaraBlur = convolutie2D(mascaTara, kernel);
//        double[][][] scoruri = new double[numOrase][inaltime][latime];
//        for (int i = 0; i < numOrase; i++) {
//            double[][] masca = new double[inaltime][latime];
//            int idReg = i + 1;
//            for (int y = 0; y < inaltime; y++)
//                for (int x = 0; x < latime; x++) if (regiuni[y][x] == idReg) masca[y][x] = 1.0;
//            double[][] mascaBlur = convolutie2D(masca, kernel);
//            for (int y = 0; y < inaltime; y++)
//                for (int x = 0; x < latime; x++)
//                    scoruri[i][y][x] = mascaBlur[y][x] / Math.max(mascaTaraBlur[y][x], 1e-5);
//        }
//        int[][] regiuniNoi = new int[inaltime][latime];
//        for (int y = 0; y < inaltime; y++) {
//            for (int x = 0; x < latime; x++) {
//                if (hartaTara[y][x] == 0) continue;
//                int bestReg = 1;
//                double maxScor = -1;
//                for (int i = 0; i < numOrase; i++) {
//                    if (scoruri[i][y][x] > maxScor) {
//                        maxScor = scoruri[i][y][x];
//                        bestReg = i + 1;
//                    }
//                }
//                regiuniNoi[y][x] = bestReg;
//            }
//        }
//        for (int i = 0; i < numOrase; i++) {
//            int ox = orase.get(i).x, oy = orase.get(i).y;
//            for (int y = 0; y < inaltime; y++)
//                for (int x = 0; x < latime; x++)
//                    if (hartaTara[y][x] == 1 && ((x - ox) * (x - ox) + (y - oy) * (y - oy) <= 64))
//                        regiuniNoi[y][x] = i + 1;
//        }
//        return regiuniNoi;
//    }
//    private static double[][] convolutie2D(double[][] img, double[] kernel) {
//        int h = img.length, w = img[0].length, half = kernel.length / 2;
//        double[][] temp = new double[h][w], out = new double[h][w];
//        for (int y = 0; y < h; y++) {
//            for (int x = 0; x < w; x++) {
//                double sum = 0;
//                for (int k = 0; k < kernel.length; k++) {
//                    int nx = x + k - half;
//                    if (nx >= 0 && nx < w) sum += img[y][nx] * kernel[k];
//                }
//                temp[y][x] = sum;
//            }
//        }
//        for (int y = 0; y < h; y++) {
//            for (int x = 0; x < w; x++) {
//                double sum = 0;
//                for (int k = 0; k < kernel.length; k++) {
//                    int ny = y + k - half;
//                    if (ny >= 0 && ny < h) sum += temp[ny][x] * kernel[k];
//                }
//                out[y][x] = sum;
//            }
//        }
//        return out;
//    }
}
