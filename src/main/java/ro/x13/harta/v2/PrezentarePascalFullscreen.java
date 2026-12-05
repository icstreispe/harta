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

public class PrezentarePascalFullscreen extends CanvasPascalBase {

    public PrezentarePascalFullscreen() {
        GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        this.latimeEcran = gd.getDisplayMode().getWidth();
        this.inaltimeEcran = gd.getDisplayMode().getHeight();

        ecran = new Frame();
        ecran.setUndecorated(true);
        ecran.setResizable(false);
        ecran.setIgnoreRepaint(true);

        setSize(latimeEcran, inaltimeEcran);
        setBackground(Color.BLACK);
        ecran.add(this);
        ascundeCursor();
        configureazaIesireFullscreen(gd);

        if (gd.isFullScreenSupported()) gd.setFullScreenWindow(ecran);
        else { ecran.setExtendedState(Frame.MAXIMIZED_BOTH); ecran.setVisible(true); }

        createBufferStrategy(2);
        requestFocus();
    }

    private void ascundeCursor() {
        Image img = Toolkit.getDefaultToolkit().createImage(new byte[0]);
        ecran.setCursor(Toolkit.getDefaultToolkit().createCustomCursor(img, new Point(0, 0), "blank"));
    }

    private void configureazaIesireFullscreen(GraphicsDevice gd) {
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    gd.setFullScreenWindow(null);
                    System.exit(0);
                }
            }
        });
    }

    public static void main(String[] args) throws Exception {
        PrezentarePascalFullscreen ui = new PrezentarePascalFullscreen();
        DateHarta date = ParserSvg.incarcaDinFisier("D:/users/mihai/romania/romania41.svg");

        VizualizatorHarta vizualizator = new VizualizatorHarta() {
            @Override
            public void laActualizareHarta(HartaRegiuni harta, int pas, int total, String etapa) {
                ui.randeazaCadru(harta, String.format("%s - Pas %d / %d", etapa, pas, total));
                asteaptaCadru(etapa);
            }
        };

        GeneratorRegiuniCore core = new GeneratorRegiuniCore(date);
        HartaRegiuni hartaFinala = core.genereaza(45, 23, vizualizator);

        ui.randeazaCadru(hartaFinala, "GATA! Total regiuni: " + date.getNumarOrase());
    }
}
