package ro.x13.harta.v2.algoritm;

import lombok.experimental.UtilityClass;
import ro.x13.harta.v2.model.DateHarta;
import ro.x13.harta.v2.model.HartaRegiuni;

import java.awt.Point;
import java.util.List;

@UtilityClass
public class NetezireGaussian {

    public HartaRegiuni aplica(HartaRegiuni sursa, int raza) {
        DateHarta date = sursa.getDateHarta();
        double[] kernel = creeazaKernelGaussian(raza);
        double[][] mascaTaraBlur = convolutie2D(extrageMascaTara(date), kernel);
        double[][][] scoruri = calculeazaScoruriRegiuni(sursa, kernel, mascaTaraBlur);

        HartaRegiuni rezultat = atribuieRegiuniDominante(scoruri, date);
        protejeazaRazaOrase(rezultat);
        return rezultat;
    }

    private double[] creeazaKernelGaussian(int raza) {
        double[] kernel = new double[raza];
        double suma = 0;
        for (int i = 0; i < raza; i++) {
            double x = -2.0 + (4.0 * i) / (raza - 1);
            kernel[i] = Math.exp(-0.5 * x * x);
            suma += kernel[i];
        }
        for (int i = 0; i < raza; i++) kernel[i] /= suma;
        return kernel;
    }

    private double[][] extrageMascaTara(DateHarta date) {
        int h = date.getInaltime(), w = date.getLatime();
        double[][] masca = new double[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) masca[y][x] = date.esteInTara(x, y) ? 1.0 : 0.0;
        }
        return masca;
    }

    private double[][][] calculeazaScoruriRegiuni(HartaRegiuni sursa, double[] kernel, double[][] mascaTaraBlur) {
        DateHarta date = sursa.getDateHarta();
        int h = date.getInaltime(), w = date.getLatime(), n = date.getNumarOrase();
        double[][][] scoruri = new double[n][h][w];

        for (int i = 0; i < n; i++) {
            double[][] mascaBlur = convolutie2D(extrageMascaRegiune(sursa, i + 1), kernel);
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    scoruri[i][y][x] = mascaBlur[y][x] / Math.max(mascaTaraBlur[y][x], 1e-5);
                }
            }
        }
        return scoruri;
    }

    private double[][] extrageMascaRegiune(HartaRegiuni sursa, int idReg) {
        int h = sursa.getInaltime(), w = sursa.getLatime();
        double[][] masca = new double[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) if (sursa.getIdRegiune(x, y) == idReg) masca[y][x] = 1.0;
        }
        return masca;
    }

    private HartaRegiuni atribuieRegiuniDominante(double[][][] scoruri, DateHarta date) {
        HartaRegiuni rezultat = new HartaRegiuni(date);
        int n = date.getNumarOrase();

        for (int y = 0; y < date.getInaltime(); y++) {
            for (int x = 0; x < date.getLatime(); x++) {
                if (!date.esteInTara(x, y)) continue;
                int bestReg = 1;
                double maxScor = -1;
                for (int i = 0; i < n; i++) {
                    if (scoruri[i][y][x] > maxScor) {
                        maxScor = scoruri[i][y][x];
                        bestReg = i + 1;
                    }
                }
                rezultat.seteazaRegiune(x, y, bestReg);
            }
        }
        return rezultat;
    }

    private void protejeazaRazaOrase(HartaRegiuni harta) {
        DateHarta date = harta.getDateHarta();
        List<Point> orase = date.getOrase();
        for (int i = 0; i < orase.size(); i++) {
            int ox = orase.get(i).x, oy = orase.get(i).y;
            for (int y = 0; y < date.getInaltime(); y++) {
                for (int x = 0; x < date.getLatime(); x++) {
                    if (date.esteInTara(x, y) && ((x - ox) * (x - ox) + (y - oy) * (y - oy) <= 64)) {
                        harta.seteazaRegiune(x, y, i + 1);
                    }
                }
            }
        }
    }

    private double[][] convolutie2D(double[][] img, double[] kernel) {
        int h = img.length, w = img[0].length, half = kernel.length / 2;
        double[][] temp = new double[h][w], out = new double[h][w];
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
}
