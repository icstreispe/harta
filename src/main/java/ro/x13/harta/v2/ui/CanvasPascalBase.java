package ro.x13.harta.v2.ui;

import lombok.SneakyThrows;
import ro.x13.harta.v2.model.HartaRegiuni;
import ro.x13.harta.v2.model.PaletaCulori;
import ro.x13.harta.v2.randare.RandatorHarta;

import java.awt.*;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;

public abstract class CanvasPascalBase extends Canvas {

    protected int latimeEcran;
    protected int inaltimeEcran;
    protected Frame ecran;
    private final PaletaCulori paleta = PaletaCulori.creeazaPaletaPascal();

    public void randeazaCadru(HartaRegiuni harta, String mesajStatus) {
        BufferStrategy bs = getBufferStrategy();
        if (bs == null) return;

        Graphics g = bs.getDrawGraphics();
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, latimeEcran, inaltimeEcran);

        BufferedImage imgHarta = RandatorHarta.creeazaImagine(harta, paleta, true, true);
        g.drawImage(imgHarta, (latimeEcran - imgHarta.getWidth()) / 2, (inaltimeEcran - imgHarta.getHeight()) / 2, null);

        deseneazaTextDos(g, mesajStatus);
        g.dispose();
        bs.show();
    }

    private void deseneazaTextDos(Graphics g, String mesajStatus) {
        g.setFont(new Font("Monospaced", Font.BOLD, 14));
        g.setColor(new Color(255, 255, 85));
        g.drawString(mesajStatus, 15, 25);

        g.setColor(new Color(170, 170, 170));
        g.drawString("[ESC] Iesire din modul grafic", 15, inaltimeEcran - 15);
    }

    @SneakyThrows
    protected static void pauzaAnimatie(int milisecunde) {
        Thread.sleep(milisecunde);
    }
}
