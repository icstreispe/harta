package ro.x13.harta.v1;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import static ro.x13.harta.v1.Algoritm.genereazaRegiuniFinisate;
import static ro.x13.harta.v1.Svg.incarcaHartaSiOraseDinSvg;

public class ModGraficPascalFull  extends ModGrafic {


    // Echivalentul lui initgraph(&gd, &gm, "") în Full Screen exclusiv
    public ModGraficPascalFull() {
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice gd = ge.getDefaultScreenDevice();

        // Preluăm rezoluția nativă a monitorului (ca getmaxx() și getmaxy() din Pascal)
        DisplayMode dm = gd.getDisplayMode();
        this.latimeEcran = dm.getWidth();
        this.inaltimeEcran = dm.getHeight();

        ecran = new Frame();
        ecran.setUndecorated(true); // Elimină bara de titlu și marginile ferestrei
        ecran.setResizable(false);
        ecran.setIgnoreRepaint(true); // Randăm noi manual, nu lăsăm Windows-ul să redeseneze

        setSize(latimeEcran, inaltimeEcran);
        setBackground(Color.BLACK);
        setIgnoreRepaint(true);

        ecran.add(this);

        // Ascundem cursorul de mouse pentru un aspect 100% DOS (opțional)
        Toolkit toolkit = Toolkit.getDefaultToolkit();
        Image blankCursorImg = toolkit.createImage(new byte[0]);
        Cursor blankCursor = toolkit.createCustomCursor(blankCursorImg, new Point(0, 0), "blank");
        ecran.setCursor(blankCursor);

        // Ieșire pe tasta ESC
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    gd.setFullScreenWindow(null); // Eliberăm ecranul înainte de închidere
                    System.exit(0);
                }
            }
        });

        // Activăm modul Full Screen exclusiv
        if (gd.isFullScreenSupported()) {
            gd.setFullScreenWindow(ecran);
        } else {
            ecran.setExtendedState(Frame.MAXIMIZED_BOTH);
            ecran.setVisible(true);
        }

        createBufferStrategy(2);
        requestFocus();
    }

    public static void main(String[] args) throws Exception {
        ModGraficPascalFull graph = new ModGraficPascalFull();

        String caleSvg = "D:/users/mihai/romania/romania2.svg";
        // Poți pune o lățime mai mare a hărții (ex: 900px) ca să se vadă mare pe tot ecranul
        RezultatHarta res = incarcaHartaSiOraseDinSvg(caleSvg, 900);

        graph.randeazaHarta(res.hartaTara, res.orase, "MOD GRAFIC VGA FULLSCREEN - Se calculeaza...");

        int[][] hartaFinala = genereazaRegiuniFinisate(res.hartaTara, res.orase, 45, 23);

        graph.randeazaHarta(hartaFinala, res.orase, "GATA! Total regiuni: " + res.orase.size());
    }
}
