package ro.x13.harta.v2.model;

import lombok.Getter;

@Getter
public class HartaRegiuni {
    private final int[][] matrice;
    private final DateHarta dateHarta;

    public HartaRegiuni(DateHarta dateHarta) {
        this.dateHarta = dateHarta;
        this.matrice = new int[dateHarta.getInaltime()][dateHarta.getLatime()];
    }

    private HartaRegiuni(int[][] matrice, DateHarta dateHarta) {
        this.matrice = matrice;
        this.dateHarta = dateHarta;
    }

    public int getInaltime() { return dateHarta.getInaltime(); }
    public int getLatime() { return dateHarta.getLatime(); }
    public int getIdRegiune(int x, int y) { return matrice[y][x]; }
    public void seteazaRegiune(int x, int y, int idRegiune) { matrice[y][x] = idRegiune; }

    public boolean estePixelTaraNeumplut(int x, int y) {
        return matrice[y][x] == 0 && dateHarta.esteInTara(x, y);
    }

    public boolean esteGranita(int x, int y) {
        int reg = matrice[y][x];
        if (reg == 0) return false;
        return (y > 0 && matrice[y - 1][x] != reg && matrice[y - 1][x] != 0) ||
               (x > 0 && matrice[y][x - 1] != reg && matrice[y][x - 1] != 0);
    }

    public HartaRegiuni copiaza() {
        int[][] clona = new int[matrice.length][];
        for (int i = 0; i < matrice.length; i++) {
            clona[i] = matrice[i].clone();
        }
        return new HartaRegiuni(clona, dateHarta);
    }

    public String genereazaRaportProcente() {
        int totalPx = 0;
        int numarOrase = dateHarta.getNumarOrase();
        int[] arii = new int[numarOrase];

        for (int[] rand : matrice) {
            for (int val : rand) {
                if (val > 0) {
                    totalPx++;
                    arii[val - 1]++;
                }
            }
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < numarOrase; i++) {
            sb.append(String.format("Regiunea %2d: %5.2f%%\n", i + 1, (arii[i] * 100.0) / totalPx));
        }
        return sb.toString();
    }
}
