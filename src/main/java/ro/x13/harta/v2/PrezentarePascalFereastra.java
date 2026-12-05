package ro.x13.harta.v2;

import ro.x13.harta.v2.algoritm.GeneratorRegiuniCore;
import ro.x13.harta.v2.io.ParserSvg;
import ro.x13.harta.v2.model.DateHarta;
import ro.x13.harta.v2.model.HartaRegiuni;
import ro.x13.harta.v2.model.VizualizatorHarta;
import ro.x13.harta.v2.ui.CanvasPascalBase;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class PrezentarePascalFereastra extends CanvasPascalBase {

    public PrezentarePascalFereastra(int latime, int inaltime, String titlu) {
        this.latimeEcran = latime;
        this.inaltimeEcran = inaltime;

        ecran = new Frame(titlu);
        ecran.setResizable(false);
        setSize(latime, inaltime);
        setBackground(Color.BLACK);

        ecran.add(this);
        ecran.pack();
        ecran.setLocationRelativeTo(null);

        configureazaEvenimenteIesire();
        ecran.setVisible(true);
        createBufferStrategy(2);
        requestFocus();
    }

    private void configureazaEvenimenteIesire() {
        ecran.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { System.exit(0); }
        });
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) System.exit(0);
            }
        });
    }

    public static void main(String[] args) throws Exception {
        DateHarta date = ParserSvg.incarcaDinFisier("D:/users/mihai/romania/romania15.svg");
        PrezentarePascalFereastra ui = new PrezentarePascalFereastra( date.getLatime() + 80, date.getInaltime() + 100, "MOD GRAFIC FEREASTRA ");

        GeneratorRegiuniCore core = new GeneratorRegiuniCore(date);
        VizualizatorHarta vizualizator = new VizualizatorHarta() {
            @Override
            public void laActualizareHarta(HartaRegiuni harta, int pas, int total, String etapa) {
                ui.randeazaCadru(harta, String.format("%s - Pas %d / %d", etapa, pas, total));
                asteaptaCadru(etapa);
            }
        };
        HartaRegiuni hartaFinala = core.genereaza(45, 23, vizualizator);

        ui.randeazaCadru(hartaFinala, "GATA! Total regiuni: " + date.getNumarOrase());
    }
}
