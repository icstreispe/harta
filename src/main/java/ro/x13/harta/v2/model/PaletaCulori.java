package ro.x13.harta.v2.model;

import lombok.Value;
import java.awt.Color;

@Value
public class PaletaCulori {
    Color[] culori;
    Color culoareFundal;
    Color culoareGranita;
    Color culoareOras;

    public Color getCuloareRegiune(int idRegiune) {
        return culori[(idRegiune - 1) % culori.length];
    }

    public static PaletaCulori creeazaPaletaPascal() {
        Color[] vga14 = {
            new Color(0, 0, 170), new Color(0, 170, 0), new Color(0, 170, 170),
            new Color(170, 0, 0), new Color(170, 0, 170), new Color(170, 85, 0),
            new Color(170, 170, 170), new Color(85, 85, 85), new Color(85, 85, 255),
            new Color(85, 255, 85), new Color(85, 255, 255), new Color(255, 85, 85),
            new Color(255, 85, 255), new Color(255, 255, 85)
        };
        return new PaletaCulori(vga14, Color.BLACK, Color.WHITE, new Color(170, 0, 0));
    }

    public static PaletaCulori creeazaPaletaModerna() {
        Color[] tab20 = {
            new Color(31, 119, 180), new Color(174, 199, 232), new Color(255, 127, 14), new Color(255, 187, 120),
            new Color(44, 160, 44), new Color(152, 223, 138), new Color(214, 39, 40), new Color(255, 152, 150),
            new Color(148, 103, 189), new Color(197, 176, 213), new Color(140, 86, 75), new Color(196, 156, 148),
            new Color(227, 119, 194), new Color(247, 182, 210), new Color(127, 127, 127), new Color(199, 199, 199),
            new Color(188, 189, 34), new Color(219, 219, 141), new Color(23, 190, 207), new Color(158, 218, 229)
        };
        return new PaletaCulori(tab20, new Color(0, 0, 0, 0), Color.WHITE, new Color(220, 38, 38));
    }
}
