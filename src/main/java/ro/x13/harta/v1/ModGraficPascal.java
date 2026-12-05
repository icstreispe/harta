package ro.x13.harta.v1;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import static ro.x13.harta.v1.Algoritm.genereazaRegiuniFinisate;
import static ro.x13.harta.v1.Svg.incarcaHartaSiOraseDinSvg;

public class ModGraficPascal extends ModGrafic {

    // Echivalentul lui initgraph(&gd, &gm, "")
    public ModGraficPascal(int latime, int inaltime, String titlu) {
        this.latimeEcran = latime;
        this.inaltimeEcran = inaltime;

        ecran = new Frame(titlu);
        ecran.setResizable(false);
        setSize(latime, inaltime);
        setBackground(Color.BLACK);

        ecran.add(this);
        ecran.pack();
        ecran.setLocationRelativeTo(null);

        ecran.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                System.exit(0);
            }
        });

        // Închidere la apăsarea tastei ESC (exact ca în Pascal: if readkey = #27 then closegraph)
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    System.exit(0);
                }
            }
        });

        ecran.setVisible(true);
        createBufferStrategy(2); // Double buffering direct în memoria video
        requestFocus();
    }




    // --- EXEMPLU DE RULARE (CA ÎN PROGRAMUL PRINCIPAL DIN PASCAL) ---
    public static void main(String[] args) throws Exception {
        // Inițializăm modul grafic 800x600 (ca initgraph)
        ModGraficPascal graph = new ModGraficPascal(800, 600, "MOD GRAFIC 800x600 - VGA 16 CULORI");

        String caleSvg = "D:/users/mihai/romania/romania2.svg";
        // Apelăm funcțiile tale existente
        RezultatHarta res = incarcaHartaSiOraseDinSvg(caleSvg, 600);

        // Desenăm harta brută inițială înainte de relaxare
        graph.randeazaHarta(res.hartaTara, res.orase, "Se calculeaza regiunile...");

        // Calculăm regiunile
        int[][] hartaFinala = genereazaRegiuniFinisate(res.hartaTara, res.orase, 45, 23);

        // Afișăm rezultatul final pe ecranul negru VGA
        graph.randeazaHarta(hartaFinala, res.orase, "GATA! Total regiuni: " + res.orase.size());
    }
}
