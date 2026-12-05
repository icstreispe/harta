package ro.x13.harta.v2.randare;

import lombok.experimental.UtilityClass;
import ro.x13.harta.v2.model.HartaRegiuni;
import ro.x13.harta.v2.model.PaletaCulori;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;

@UtilityClass
public class RandatorHarta {

    private static final Color CULOARE_TARA_NEUMPLUTA = new Color(45, 45, 45);

    public BufferedImage creeazaImagine(HartaRegiuni harta, PaletaCulori paleta,
                                        boolean arataGranite, boolean arataOrase) {
        int h = harta.getInaltime();
        int w = harta.getLatime();
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);

        deseneazaPixeliRegiuni(img, harta, paleta, arataGranite);
        if (arataOrase) {
            deseneazaOrase(img, harta.getDateHarta().getOrase(), paleta);
        }
        return img;
    }

    private void deseneazaPixeliRegiuni(BufferedImage img, HartaRegiuni harta,
                                        PaletaCulori paleta, boolean arataGranite) {
        for (int y = 0; y < harta.getInaltime(); y++) {
            for (int x = 0; x < harta.getLatime(); x++) {
                int reg = harta.getIdRegiune(x, y);
                if (reg > 0) {
                    boolean granita = arataGranite && harta.esteGranita(x, y);
                    Color c = granita ? paleta.getCuloareGranita() : paleta.getCuloareRegiune(reg);
                    img.setRGB(x, y, c.getRGB());
                } else if (harta.estePixelTaraNeumplut(x, y)) {
                    img.setRGB(x, y, CULOARE_TARA_NEUMPLUTA.getRGB());
                } else {
                    img.setRGB(x, y, paleta.getCuloareFundal().getRGB());
                }
            }
        }
    }

    private void deseneazaOrase(BufferedImage img, List<Point> orase, PaletaCulori paleta) {
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (Point p : orase) {
            g2.setColor(paleta.getCuloareOras());
            g2.fillOval(p.x - 4, p.y - 4, 8, 8);
            g2.setColor(paleta.getCuloareGranita());
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawOval(p.x - 4, p.y - 4, 8, 8);
        }
        g2.dispose();
    }
}
