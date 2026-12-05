package ro.x13.harta.v1;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

import static ro.x13.harta.v1.Algoritm.genereazaRegiuniFinisate;
import static ro.x13.harta.v1.Svg.incarcaHartaSiOraseDinSvg;

public class GeneratorRegiuniUI extends JFrame {

    private String caleFisierSvg = "D:/users/mihai/romania/romania3.svg";

    private int[][] hartaRegiuni;
    private List<Point> orase;

    // Componente UI
    private final PanouHarta panouHarta;
    private final JSpinner spinIteratii;
    private final JSpinner spinNetezire;
    private final JSpinner spinLatime;
    private final JCheckBox chkGranițe;
    private final JCheckBox chkOrase;
    private final JTextArea zonaStatistici;
    private final JButton btnGenereaza;
    private final JButton btnSalveaza;
    private final JLabel lblStatus;

    public GeneratorRegiuniUI() {
        super("Generator Regiuni Administrative - Java Swing");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // 1. Panoul central de desenare
        panouHarta = new PanouHarta();
        add(panouHarta, BorderLayout.CENTER);

        // 2. Panoul lateral de control
        JPanel panouControl = new JPanel();
        panouControl.setLayout(new BoxLayout(panouControl, BoxLayout.Y_AXIS));
        panouControl.setBorder(new EmptyBorder(15, 15, 15, 15));
        panouControl.setPreferredSize(new Dimension(280, 650));

        JButton btnAlegeSvg = new JButton("Încarcă alt fișier SVG...");
        btnAlegeSvg.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnAlegeSvg.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        btnAlegeSvg.addActionListener(e -> alegeFisierSvg());

        spinLatime = new JSpinner(new SpinnerNumberModel(600, 300, 1500, 50));
        spinIteratii = new JSpinner(new SpinnerNumberModel(45, 5, 150, 5));
        spinNetezire = new JSpinner(new SpinnerNumberModel(23, 3, 51, 2));

        chkGranițe = new JCheckBox("Afișează granițe albe", true);
        chkOrase = new JCheckBox("Afișează centrele orașelor", true);
        chkGranițe.addActionListener(e -> panouHarta.repaint());
        chkOrase.addActionListener(e -> panouHarta.repaint());

        btnGenereaza = new JButton("Recalculează Harta");
        btnGenereaza.setBackground(new Color(37, 99, 235));
        btnGenereaza.setForeground(Color.WHITE);
        btnGenereaza.setFocusPainted(false);
        btnGenereaza.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnGenereaza.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnGenereaza.addActionListener(e -> ruleazaInBackground());

        btnSalveaza = new JButton("Salvează Imaginea (PNG)");
        btnSalveaza.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSalveaza.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        btnSalveaza.addActionListener(e -> salveazaPng());

        zonaStatistici = new JTextArea();
        zonaStatistici.setEditable(false);
        zonaStatistici.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollStats = new JScrollPane(zonaStatistici);
        scrollStats.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Adăugare elemente în panoul lateral
        panouControl.add(btnAlegeSvg);
        panouControl.add(Box.createVerticalStrut(15));
        panouControl.add(creeazaRandParametru("Lățime hartă (px):", spinLatime));
        panouControl.add(Box.createVerticalStrut(8));
        panouControl.add(creeazaRandParametru("Iterații relaxare:", spinIteratii));
        panouControl.add(Box.createVerticalStrut(8));
        panouControl.add(creeazaRandParametru("Rază netezire:", spinNetezire));
        panouControl.add(Box.createVerticalStrut(12));
        panouControl.add(chkGranițe);
        panouControl.add(chkOrase);
        panouControl.add(Box.createVerticalStrut(15));
        panouControl.add(btnGenereaza);
        panouControl.add(Box.createVerticalStrut(8));
        panouControl.add(btnSalveaza);
        panouControl.add(Box.createVerticalStrut(15));
        panouControl.add(new JLabel("Distribuție suprafețe:"));
        panouControl.add(Box.createVerticalStrut(5));
        panouControl.add(scrollStats);

        add(panouControl, BorderLayout.EAST);

        // 3. Bara de status din partea de jos
        lblStatus = new JLabel(" Pregătit.");
        lblStatus.setBorder(new EmptyBorder(5, 10, 5, 10));
        add(lblStatus, BorderLayout.SOUTH);

        setSize(980, 680);
        setLocationRelativeTo(null);

        // Pornim calculul inițial automat
        ruleazaInBackground();
    }

    private JPanel creeazaRandParametru(String text, JSpinner spinner) {
        JPanel p = new JPanel(new BorderLayout(5, 0));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(new JLabel(text), BorderLayout.WEST);
        spinner.setPreferredSize(new Dimension(75, 26));
        p.add(spinner, BorderLayout.EAST);
        return p;
    }

    private void alegeFisierSvg() {
        JFileChooser chooser = new JFileChooser(new File(caleFisierSvg).getParent());
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            caleFisierSvg = chooser.getSelectedFile().getAbsolutePath();
            ruleazaInBackground();
        }
    }

    // Rulăm algoritmul pe un thread separat (SwingWorker) ca să nu blocăm fereastra
    private void ruleazaInBackground() {
        btnGenereaza.setEnabled(false);
        lblStatus.setText(" Se calculează regiunile... vă rugăm așteptați.");

        int latime = (int) spinLatime.getValue();
        int iteratii = (int) spinIteratii.getValue();
        int razaNetezire = (int) spinNetezire.getValue();

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            long timpExecutie;

            @Override
            protected Void doInBackground() throws Exception {
                long start = System.currentTimeMillis();
                RezultatHarta res = incarcaHartaSiOraseDinSvg(caleFisierSvg, latime);
                orase = res.orase;
                hartaRegiuni = genereazaRegiuniFinisate(res.hartaTara, orase, iteratii, razaNetezire);
                timpExecutie = System.currentTimeMillis() - start;
                return null;
            }

            @Override
            protected void done() {
                try {
                    get(); // Verificăm dacă au apărut erori
                    actualizeazaStatistici();
                    panouHarta.repaint();
                    lblStatus.setText(String.format(" Gata! %d regiuni generate în %d ms.", orase.size(), timpExecutie));
                } catch (Exception ex) {
                    lblStatus.setText(" Eroare: " + ex.getCause().getMessage());
                    JOptionPane.showMessageDialog(GeneratorRegiuniUI.this, ex.getCause().getMessage(), "Eroare", JOptionPane.ERROR_MESSAGE);
                } finally {
                    btnGenereaza.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void actualizeazaStatistici() {
        int totalPx = 0;
        int[] arii = new int[orase.size()];
        for (int[] row : hartaRegiuni) {
            for (int val : row) {
                if (val > 0) {
                    totalPx++;
                    arii[val - 1]++;
                }
            }
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < orase.size(); i++) {
            double procent = ((double) arii[i] / totalPx) * 100.0;
            sb.append(String.format("Regiunea %2d: %5.2f%%\n", i + 1, procent));
        }
        zonaStatistici.setText(sb.toString());
        zonaStatistici.setCaretPosition(0);
    }

    private void salveazaPng() {
        if (hartaRegiuni == null) return;
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("harta_regiuni.png"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                BufferedImage img = panouHarta.genereazaImagine();
                ImageIO.write(img, "png", chooser.getSelectedFile());
                lblStatus.setText(" Imagine salvată cu succes!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Eroare la salvare: " + ex.getMessage());
            }
        }
    }

    // --- PANOU GRAFIC PERSONALIZAT PENTRU DESENARE ---
    class PanouHarta extends JPanel {
        private final Color[] paleta = {
            new Color(31, 119, 180), new Color(174, 199, 232), new Color(255, 127, 14), new Color(255, 187, 120),
            new Color(44, 160, 44), new Color(152, 223, 138), new Color(214, 39, 40), new Color(255, 152, 150),
            new Color(148, 103, 189), new Color(197, 176, 213), new Color(140, 86, 75), new Color(196, 156, 148),
            new Color(227, 119, 194), new Color(247, 182, 210), new Color(127, 127, 127), new Color(199, 199, 199),
            new Color(188, 189, 34), new Color(219, 219, 141), new Color(23, 190, 207), new Color(158, 218, 229)
        };

        public PanouHarta() {
            setBackground(new Color(245, 247, 250));
            setBorder(BorderFactory.createLineBorder(new Color(210, 214, 220)));
        }

        public BufferedImage genereazaImagine() {
            int h = hartaRegiuni.length;
            int w = hartaRegiuni[0].length;
            BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);

            boolean deseneazaGranite = chkGranițe.isSelected();

            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int reg = hartaRegiuni[y][x];
                    if (reg == 0) {
                        img.setRGB(x, y, 0x00000000); // Fundal transparent
                    } else {
                        boolean granita = false;
                        if (deseneazaGranite) {
                            if (y > 0 && hartaRegiuni[y - 1][x] != reg && hartaRegiuni[y - 1][x] != 0) granita = true;
                            if (x > 0 && hartaRegiuni[y][x - 1] != reg && hartaRegiuni[y][x - 1] != 0) granita = true;
                        }
                        img.setRGB(x, y, granita ? Color.WHITE.getRGB() : paleta[(reg - 1) % paleta.length].getRGB());
                    }
                }
            }
            if (chkOrase.isSelected() && orase != null) {
                Graphics2D g2 = img.createGraphics();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                for (Point p : orase) {
                    g2.setColor(new Color(220, 38, 38));
                    g2.fillOval(p.x - 4, p.y - 4, 8, 8);
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(1.2f));
                    g2.drawOval(p.x - 4, p.y - 4, 8, 8);
                }
                g2.dispose();
            }
            return img;
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (hartaRegiuni == null) return;
            BufferedImage img = genereazaImagine();
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
// Scalare proporțională pentru a încadra harta frumos în fereastră
            double scaleX = (double) (getWidth() - 40) / img.getWidth();
            double scaleY = (double) (getHeight() - 40) / img.getHeight();
            double scale = Math.min(scaleX, scaleY);
            int drawW = (int) (img.getWidth() * scale);
            int drawH = (int) (img.getHeight() * scale);
            int offsetX = (getWidth() - drawW) / 2;
            int offsetY = (getHeight() - drawH) / 2;
            g2.drawImage(img, offsetX, offsetY, drawW, drawH, null);
        }
    }


    public static void main(String[] args) {
        try {
// Activează aspectul nativ al sistemului de operare (Windows/macOS)
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new GeneratorRegiuniUI().setVisible(true));
    }
}