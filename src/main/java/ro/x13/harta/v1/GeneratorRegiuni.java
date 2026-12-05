package ro.x13.harta.v1;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;

import static ro.x13.harta.v1.Algoritm.genereazaRegiuniFinisate;
import static ro.x13.harta.v1.Svg.incarcaHartaSiOraseDinSvg;

public class GeneratorRegiuni {


    private static void afiseazaHarta(int[][] regiuni, List<Point> orase) {
        int h = regiuni.length;
        int w = regiuni[0].length;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
// Paletă de 20 culori (similară cu tab20 din matplotlib)
        Color[] paleta = {
                new Color(31, 119, 180), new Color(174, 199, 232), new Color(255, 127, 14), new Color(255, 187, 120),
                new Color(44, 160, 44), new Color(152, 223, 138), new Color(214, 39, 40), new Color(255, 152, 150),
                new Color(148, 103, 189), new Color(197, 176, 213), new Color(140, 86, 75), new Color(196, 156, 148),
                new Color(227, 119, 194), new Color(247, 182, 210), new Color(127, 127, 127), new Color(199, 199, 199),
                new Color(188, 189, 34), new Color(219, 219, 141), new Color(23, 190, 207), new Color(158, 218, 229)
        };
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int reg = regiuni[y][x];
                if (reg == 0) {
                    img.setRGB(x, y, Color.WHITE.getRGB());
                } else {
// Verificăm dacă pixelul este pe graniță pentru a desena conturul alb
                    boolean granita = false;
                    if (y > 0 && regiuni[y - 1][x] != reg && regiuni[y - 1][x] != 0) granita = true;
                    if (x > 0 && regiuni[y][x - 1] != reg && regiuni[y][x - 1] != 0) granita = true;
                    if (granita) {
                        img.setRGB(x, y, Color.WHITE.getRGB());
                    } else {
                        img.setRGB(x, y, paleta[(reg - 1) % paleta.length].getRGB());
                    }
                }
            }
        }
        Graphics2D g2d = img.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (Point p : orase) {
            g2d.setColor(new Color(220, 38, 38)); // #dc2626
            g2d.fillOval(p.x - 4, p.y - 4, 8, 8);
            g2d.setColor(Color.WHITE);
            g2d.drawOval(p.x - 4, p.y - 4, 8, 8);
        }
        g2d.dispose();
        JFrame frame = new JFrame("Harta finală - " + orase.size() + " regiuni");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(new JLabel(new ImageIcon(img)));
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // --- RULARE ---
    public static void main(String[] args) throws Exception {
        String caleFisierSvg = "D:/users/mihai/romania/romania2.svg";
        RezultatHarta res = incarcaHartaSiOraseDinSvg(caleFisierSvg, 600);
        int[][] hartaRegiuni = genereazaRegiuniFinisate(res.hartaTara, res.orase, 45, 23);
        int totalPx = 0;
        int[] arii = new int[res.orase.size()];
        for (int[] row : hartaRegiuni) {
            for (int val : row) {
                if (val > 0) {
                    totalPx++;
                    arii[val - 1]++;
                }
            }
        }
        for (int i = 0; i < res.orase.size(); i++) {
            double procent = ((double) arii[i] / totalPx) * 100.0;
            System.out.printf("Regiunea %2d: %.2f%%%n", i + 1, procent);
        }
        SwingUtilities.invokeLater(() -> afiseazaHarta(hartaRegiuni, res.orase));
    }
}