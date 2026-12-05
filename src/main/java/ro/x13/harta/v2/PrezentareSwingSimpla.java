package ro.x13.harta.v2;

import ro.x13.harta.v2.algoritm.GeneratorRegiuniCore;
import ro.x13.harta.v2.io.ParserSvg;
import ro.x13.harta.v2.model.DateHarta;
import ro.x13.harta.v2.model.HartaRegiuni;
import ro.x13.harta.v2.model.PaletaCulori;
import ro.x13.harta.v2.model.VizualizatorHarta;
import ro.x13.harta.v2.randare.RandatorHarta;

import javax.swing.*;
import java.awt.image.BufferedImage;

public class PrezentareSwingSimpla {

    private static final PaletaCulori PALETA = PaletaCulori.creeazaPaletaModerna();

    public static void main(String[] args) throws Exception {
        DateHarta date = ParserSvg.incarcaDinFisier("D:/users/mihai/romania/romania16.svg");
        JLabel hartaLbl = new JLabel();
        JFrame fereastra = creeazaFereastra(hartaLbl, date);


        GeneratorRegiuniCore core = new GeneratorRegiuniCore(date);
        HartaRegiuni hartaFinala = core.genereaza(45, 23, new VizualizatorHarta() {
            @Override
            public void laActualizareHarta(HartaRegiuni harta, int pas, int total, String etapa) {
                actualizeazaImagine(hartaLbl, fereastra, harta, String.format("%s - Pas %d / %d", etapa, pas, total));
                asteaptaCadru(etapa);
            }
        });

        actualizeazaImagine(hartaLbl, fereastra, hartaFinala, "Harta finală - " + date.getNumarOrase() + " regiuni");
        System.out.println(hartaFinala.genereazaRaportProcente());
    }

    private static JFrame creeazaFereastra(JLabel etichetaHarta, DateHarta date) {
        BufferedImage imgInitiala = RandatorHarta.creeazaImagine(new HartaRegiuni(date), PALETA, true, true);
        etichetaHarta.setIcon(new ImageIcon(imgInitiala));

        JFrame frame = new JFrame("Se inițializează harta...");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(etichetaHarta);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        return frame;
    }

    private static void actualizeazaImagine(JLabel eticheta, JFrame fereastra, HartaRegiuni harta, String titlu) {
        BufferedImage img = RandatorHarta.creeazaImagine(harta, PALETA, true, true);
        SwingUtilities.invokeLater(() -> {
            eticheta.setIcon(new ImageIcon(img));
            fereastra.setTitle(titlu);
        });
    }
}
