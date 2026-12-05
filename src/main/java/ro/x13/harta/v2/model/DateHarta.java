package ro.x13.harta.v2.model;

import lombok.Getter;
import java.awt.Point;
import java.util.Collections;
import java.util.List;

@Getter
public class DateHarta {
    private final int[][] matriceTara;
    private final List<Point> orase;

    public DateHarta(int[][] matriceTara, List<Point> orase) {
        this.matriceTara = matriceTara;
        this.orase = Collections.unmodifiableList(orase);
    }

    public int getInaltime() { return matriceTara.length; }
    public int getLatime() { return matriceTara[0].length; }
    public int getNumarOrase() { return orase.size(); }

    public boolean esteInTara(int x, int y) {
        return y >= 0 && y < getInaltime() && x >= 0 && x < getLatime() && matriceTara[y][x] == 1;
    }

    public int numaraPixeliTara() {
        int total = 0;
        for (int[] rand : matriceTara) {
            for (int val : rand) if (val == 1) total++;
        }
        return total;
    }
}
