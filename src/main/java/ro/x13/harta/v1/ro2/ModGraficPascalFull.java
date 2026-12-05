package ro.x13.harta.v1.ro2;

import ro.x13.harta.v1.ModGrafic;
import ro.x13.harta.v1.RezultatHarta;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.concurrent.atomic.AtomicInteger;

import static ro.x13.harta.v1.Svg.incarcaHartaSiOraseDinSvg;
import static ro.x13.harta.v1.ro2.Algoritm.genereazaRegiuniFinisate;

public class ModGraficPascalFull extends ModGrafic {

    public ModGraficPascalFull() {
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice gd = ge.getDefaultScreenDevice();

        DisplayMode dm = gd.getDisplayMode();
        this.latimeEcran = dm.getWidth();
        this.inaltimeEcran = dm.getHeight();

        ecran = new Frame();
        ecran.setUndecorated(true);
        ecran.setResizable(false);
        ecran.setIgnoreRepaint(true);

        setSize(latimeEcran, inaltimeEcran);
        setBackground(Color.BLACK);
        setIgnoreRepaint(true);

        ecran.add(this);

        Toolkit toolkit = Toolkit.getDefaultToolkit();
        Image blankCursorImg = toolkit.createImage(new byte[0]);
        Cursor blankCursor = toolkit.createCustomCursor(blankCursorImg, new Point(0, 0), "blank");
        ecran.setCursor(blankCursor);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    gd.setFullScreenWindow(null);
                    System.exit(0);
                }
            }
        });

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
        RezultatHarta res = incarcaHartaSiOraseDinSvg(caleSvg, 900);

        graph.randeazaHarta(res.hartaTara, res.orase, "MOD GRAFIC VGA FULLSCREEN - Se calculeaza...");

        AtomicInteger cadru = new AtomicInteger(0);

        // Apelăm algoritmul și îi dăm instrucțiunea de desenare pentru fiecare pas intermediar
        int[][] hartaFinala = genereazaRegiuniFinisate(res.hartaTara, res.orase, 45, 23, hartaIntermediara -> {
            int nrCadru = cadru.incrementAndGet();
            graph.randeazaHarta(hartaIntermediara, res.orase, "CALCUL LIVE... Cadru: " + nrCadru);
            
            sleep(10);
        });

        graph.randeazaHarta(hartaFinala, res.orase, "GATA! Total regiuni: " + res.orase.size());
    }

    private static void sleep(int i) {
        // Opțional: o mică pauză (ex. 10 ms) dacă se mișcă prea repede și vrei să vezi animația
        try {
            Thread.sleep(i);
        } catch (InterruptedException ignored) {}
    }
}
