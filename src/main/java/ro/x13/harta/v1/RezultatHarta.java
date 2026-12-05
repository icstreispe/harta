package ro.x13.harta.v1;


import java.awt.Point;
import java.util.List;

public class RezultatHarta {
    public int[][] hartaTara;
    public List<Point> orase;

    RezultatHarta(int[][] hartaTara, List<Point> orase) {
        this.hartaTara = hartaTara;
        this.orase = orase;
    }
}

// --- CLASE ȘI METODE PENTRU ALGORITM (IDENTICE CU VERSIUNEA ANTERIOARĂ) ---
//static class RezultatHarta {
//    int[][] hartaTara;
//    List orase;
//    RezultatHarta(int[][] hartaTara, List orase) {
//        this.hartaTara = hartaTara;
//        this.orase = orase;
//    }
//}