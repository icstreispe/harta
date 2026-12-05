package ro.x13.harta.v2;

import ro.x13.harta.v2.algoritm.GeneratorRegiuniCore;
import ro.x13.harta.v2.io.ParserSvg;
import ro.x13.harta.v2.model.DateHarta;
import ro.x13.harta.v2.model.HartaRegiuni;
import ro.x13.harta.v2.model.PaletaCulori;
import ro.x13.harta.v2.model.VizualizatorHarta;
import ro.x13.harta.v2.randare.RandatorHarta;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

public class PrezentareSwingAvansata extends JFrame {

    private String caleFisierSvg = "D:/users/mihai/romania/romania15.svg";
    private HartaRegiuni hartaRegiuni;

    private final PanouHarta hartaPanou = new PanouHarta();
    private final JSpinner iteratiiSpin = new JSpinner(new SpinnerNumberModel(45, 5, 150, 5));
    private final JSpinner netezireSpin = new JSpinner(new SpinnerNumberModel(23, 3, 51, 2));
    private final JSpinner latimeSpin = new JSpinner(new SpinnerNumberModel(600, 300, 1500, 50));
    private final JCheckBox graniteChk = new JCheckBox("Afișează granițe albe", true);
    private final JCheckBox oraseChk = new JCheckBox("Afișează centrele orașelor", true);
    private final JCheckBox liveChk = new JCheckBox("Animație calcul live", true);
    private final JCheckBox dimensiuneSvgChk = new JCheckBox("Dimensiune nativă din SVG", true);
    private final JTextArea statisticiZona = new JTextArea();
    private final JButton genereazaBtn = new JButton("Recalculează Harta");
    private final JLabel statusLbl = new JLabel(" Pregătit.");


    public PrezentareSwingAvansata() {
        super("Generator Regiuni Administrative - Java Swing");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(hartaPanou, BorderLayout.CENTER);
        add(creeazaPanouControl(), BorderLayout.EAST);
        statusLbl.setBorder(new EmptyBorder(5, 10, 5, 10));
        add(statusLbl, BorderLayout.SOUTH);

        // 1. În constructorul PrezentareAvansataSwing(), înlocuiește setSize(980, 680) cu:
        hartaPanou.setPreferredSize(new Dimension(660, 520));
        pack();
        setLocationRelativeTo(null);

//        setSize(980, 680);
        setLocationRelativeTo(null);
        ruleazaInBackground();

    }

    private JPanel creeazaPanouControl() {
        JPanel panou = new JPanel();
        panou.setLayout(new BoxLayout(panou, BoxLayout.Y_AXIS));
        panou.setBorder(new EmptyBorder(15, 15, 15, 15));
        panou.setPreferredSize(new Dimension(280, 650));

        JButton btnAlege = creeazaButon("Încarcă alt fișier SVG...", e -> alegeFisierSvg());
        JButton btnSalveaza = creeazaButon("Salvează Imaginea (PNG)", e -> salveazaPng());
        configureazaButonPrincipal();

        graniteChk.addActionListener(e -> hartaPanou.repaint());
        oraseChk.addActionListener(e -> hartaPanou.repaint());
        statisticiZona.setEditable(false);
        statisticiZona.setFont(new Font("Monospaced", Font.PLAIN, 12));

        panou.add(btnAlege);
        panou.add(Box.createVerticalStrut(12));
        panou.add(creeazaRandParametru("Lățime hartă (px):", latimeSpin));
        panou.add(creeazaRandParametru("Iterații relaxare:", iteratiiSpin));
        panou.add(creeazaRandParametru("Rază netezire:", netezireSpin));
        panou.add(Box.createVerticalStrut(8));
        panou.add(graniteChk);
        panou.add(oraseChk);
        panou.add(liveChk);
        panou.add(dimensiuneSvgChk);
        panou.add(Box.createVerticalStrut(12));
        panou.add(genereazaBtn);
        panou.add(Box.createVerticalStrut(8));
        panou.add(btnSalveaza);
        panou.add(Box.createVerticalStrut(12));
        panou.add(new JScrollPane(statisticiZona));
        return panou;
    }

    private void configureazaButonPrincipal() {
        genereazaBtn.setBackground(new Color(37, 99, 235));
        genereazaBtn.setForeground(Color.WHITE);
        genereazaBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        genereazaBtn.addActionListener(e -> ruleazaInBackground());
    }

    private JButton creeazaButon(String text, java.awt.event.ActionListener actiune) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        btn.addActionListener(actiune);
        return btn;
    }

    private JPanel creeazaRandParametru(String text, JSpinner spinner) {
        JPanel p = new JPanel(new BorderLayout(5, 0));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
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

    private void ruleazaInBackground() {
        genereazaBtn.setEnabled(false);
        int latime = (int) this.latimeSpin.getValue();
        int iteratii = (int) iteratiiSpin.getValue();
        int raza = (int) netezireSpin.getValue();
        boolean animatie = liveChk.isSelected();

        new SwingWorker<Void, HartaRegiuni>() {
            long timpStart;

            @Override
            protected Void doInBackground() throws Exception {
                timpStart = System.currentTimeMillis();

                boolean folosesteNativ = dimensiuneSvgChk.isSelected();
                DateHarta date = folosesteNativ
                        ? ParserSvg.incarcaDinFisier(caleFisierSvg)
                        : ParserSvg.incarcaDinFisier(caleFisierSvg, (int) PrezentareSwingAvansata.this.latimeSpin.getValue());

                SwingUtilities.invokeLater(() -> {
                    if (folosesteNativ) PrezentareSwingAvansata.this.latimeSpin.setValue(date.getLatime());
                    ajusteazaDimensiuneFereastra(date);
                });


                GeneratorRegiuniCore core = new GeneratorRegiuniCore(date);

                VizualizatorHarta vizualizator = new VizualizatorHarta() {
                    @Override
                    public void laActualizareHarta(HartaRegiuni harta, int pas, int tot, String etapa) {
                        publish(harta);
                        SwingUtilities.invokeLater(() -> statusLbl.setText(String.format(" %s (%d/%d)...", etapa, pas, tot)));
                        asteaptaCadru(etapa);
                    }
                };
                hartaRegiuni = core.genereaza(iteratii, raza, animatie ? vizualizator : null);
                return null;
            }

            @Override
            protected void process(List<HartaRegiuni> cadre) {
                hartaRegiuni = cadre.get(cadre.size() - 1);
                hartaPanou.repaint();
            }

            @Override
            protected void done() {
                try {
                    get();
                    statisticiZona.setText(hartaRegiuni.genereazaRaportProcente());
                    statisticiZona.setCaretPosition(0);
                    hartaPanou.repaint();
                    statusLbl.setText(String.format(" Gata! %d regiuni în %d ms.",
                            hartaRegiuni.getDateHarta().getNumarOrase(), System.currentTimeMillis() - timpStart));
                } catch (Exception ex) {
                    statusLbl.setText(" Eroare: " + ex.getCause().getMessage());
                } finally {
                    genereazaBtn.setEnabled(true);
                }
            }
        }.execute();
    }

    private void salveazaPng() {
        if (hartaRegiuni == null) return;
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("harta_regiuni.png"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                ImageIO.write(hartaPanou.genereazaImagine(), "png", chooser.getSelectedFile());
                statusLbl.setText(" Imagine salvată!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Eroare la salvare: " + ex.getMessage());
            }
        }
    }

    class PanouHarta extends JPanel {
        private final PaletaCulori paleta = PaletaCulori.creeazaPaletaModerna();

        public PanouHarta() {
            setBackground(new Color(245, 247, 250));
            setBorder(BorderFactory.createLineBorder(new Color(210, 214, 220)));
        }

        public BufferedImage genereazaImagine() {
            return RandatorHarta.creeazaImagine(hartaRegiuni, paleta, graniteChk.isSelected(), oraseChk.isSelected());
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (hartaRegiuni == null) return;
            BufferedImage img = genereazaImagine();
            double scale = Math.min((double) (getWidth() - 40) / img.getWidth(), (double) (getHeight() - 40) / img.getHeight());
            int w = (int) (img.getWidth() * scale), h = (int) (img.getHeight() * scale);
            g.drawImage(img, (getWidth() - w) / 2, (getHeight() - h) / 2, w, h, null);
        }
    }
    private void ajusteazaDimensiuneFereastra(DateHarta date) {
        Rectangle ecranUtil = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int latimePanouControl = 300;
        int margine = 40;

        int latimeDorita = Math.min(date.getLatime() + margine, ecranUtil.width - latimePanouControl);
        int inaltimeDorita = Math.min(date.getInaltime() + margine, ecranUtil.height - 60);

        hartaPanou.setPreferredSize(new Dimension(Math.max(400, latimeDorita), Math.max(350, inaltimeDorita)));
        pack();
        setLocationRelativeTo(null);
    }


    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new PrezentareSwingAvansata().setVisible(true));
    }
}
