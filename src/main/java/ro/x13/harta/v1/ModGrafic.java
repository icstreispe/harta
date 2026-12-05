package ro.x13.harta.v1;

import java.awt.*;
import java.awt.image.BufferStrategy;
import java.util.List;

public class ModGrafic extends Canvas {

    protected int latimeEcran;
    protected int inaltimeEcran;
    protected Frame ecran;

    // Paleta clasică de 16 culori EGA/VGA din Turbo Pascal (unit Graph)
    public static final Color[] PALETA_PASCAL = {
            new Color(0, 0, 0),       // 0: Black
            new Color(0, 0, 170),     // 1: Blue
            new Color(0, 170, 0),     // 2: Green
            new Color(0, 170, 170),   // 3: Cyan
            new Color(170, 0, 0),     // 4: Red
            new Color(170, 0, 170),   // 5: Magenta
            new Color(170, 85, 0),    // 6: Brown
            new Color(170, 170, 170), // 7: LightGray
            new Color(85, 85, 85),    // 8: DarkGray
            new Color(85, 85, 255),   // 9: LightBlue
            new Color(85, 255, 85),   // 10: LightGreen
            new Color(85, 255, 255),  // 11: LightCyan
            new Color(255, 85, 85),   // 12: LightRed
            new Color(255, 85, 255),  // 13: LightMagenta
            new Color(255, 255, 85),  // 14: Yellow
            new Color(255, 255, 255)  // 15: White
    };

    public void randeazaHarta(int[][] hartaRegiuni, List<Point> orase, String mesajStatus) {
        BufferStrategy bs = getBufferStrategy();
        if (bs == null) return;

        Graphics g = bs.getDrawGraphics();

        // 1. cleardevice() -> Index 0 (Black)
        g.setColor(PALETA_PASCAL[0]);
        g.fillRect(0, 0, latimeEcran, inaltimeEcran);

        int h = hartaRegiuni.length;
        int w = hartaRegiuni[0].length;
        int offsetX = (latimeEcran - w) / 2;
        int offsetY = (inaltimeEcran - h) / 2;

        // 2. Desenare pixel cu pixel (ca putpixel(x, y, color))
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int reg = hartaRegiuni[y][x];
                if (reg > 0) {
                    boolean granita = (y > 0 && hartaRegiuni[y - 1][x] != reg && hartaRegiuni[y - 1][x] != 0) ||
                            (x > 0 && hartaRegiuni[y][x - 1] != reg && hartaRegiuni[y][x - 1] != 0);

                    if (granita) {
                        g.setColor(PALETA_PASCAL[15]); // White (15)
                    } else {
                        int indexCuloare = 1 + ((reg - 1) % 14);
                        g.setColor(PALETA_PASCAL[indexCuloare]);
                    }
                    g.fillRect(offsetX + x, offsetY + y, 1, 1); // putpixel
                }
            }
        }

        // 3. Desenare orașe (ca setcolor(RED); circle(x, y, 4);)
        for (Point p : orase) {
            int px = offsetX + p.x;
            int py = offsetY + p.y;
            g.setColor(PALETA_PASCAL[4]);  // Red (4)
            g.fillOval(px - 3, py - 3, 6, 6);
            g.setColor(PALETA_PASCAL[15]); // White (15)
            g.drawOval(px - 3, py - 3, 6, 6);
        }

        // 4. Text brut în stil DOS (outtextxy)
        g.setFont(new Font("Monospaced", Font.BOLD, 14));
        g.setColor(PALETA_PASCAL[14]); // Yellow (14)
        g.drawString(mesajStatus, 15, 25);

        g.setColor(PALETA_PASCAL[7]);  // LightGray (7)
        g.drawString("[ESC] Iesire din modul grafic", 15, inaltimeEcran - 15);

        g.dispose();
        bs.show();
    }
}
