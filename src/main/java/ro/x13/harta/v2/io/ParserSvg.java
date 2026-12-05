package ro.x13.harta.v2.io;

import lombok.experimental.UtilityClass;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import ro.x13.harta.v2.model.DateHarta;

import javax.xml.parsers.DocumentBuilderFactory;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@UtilityClass
public class ParserSvg {

    private static final Pattern TOKEN_PATTERN = Pattern.compile("([MmLlHhVvCcZz])|([-+]?(?:\\d+\\.\\d+|\\.\\d+|\\d+)(?:[eE][-+]?\\d+)?)");

    public DateHarta incarcaDinFisier(String caleSvg) throws Exception {
        return incarcaDinFisier(caleSvg, -1);
    }

    public DateHarta incarcaDinFisier(String caleSvg, int latimeDorita) throws Exception {
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new File(caleSvg));
        Element root = doc.getDocumentElement();

        List<Path2D.Double> cai = extrageCaiSvg(doc);
        if (cai.isEmpty()) {
            throw new IllegalArgumentException("Nu s-au găsit contururi <path> în fișierul SVG.");
        }

        Path2D.Double conturTara = gasesteCelMaiLungContur(cai);
        Rectangle2D bounds = conturTara.getBounds2D();

        int latimeFinala = (latimeDorita > 0) ? latimeDorita : extrageLatimeNativaSvg(root, bounds);
        double scara = (latimeFinala - 20.0) / bounds.getWidth();
        int inaltimeFinala = (int) Math.round(bounds.getHeight() * scara + 20.0);

        AffineTransform transformare = creeazaTransformare(bounds, scara);
        int[][] matriceTara = rasterizeazaTara(conturTara, transformare, latimeFinala, inaltimeFinala);
        List<Point> orase = extrageOrase(doc, matriceTara, transformare);

        return new DateHarta(matriceTara, orase);
    }

    private int extrageLatimeNativaSvg(Element root, Rectangle2D bounds) {
        String widthAttr = root.getAttribute("width").replaceAll("[^0-9.]", "");
        if (!widthAttr.isEmpty()) {
            return (int) Math.round(Double.parseDouble(widthAttr));
        }
        String viewBox = root.getAttribute("viewBox").trim();
        if (!viewBox.isEmpty()) {
            String[] parti = viewBox.split("[\\s,]+");
            if (parti.length >= 3) {
                return (int) Math.round(Double.parseDouble(parti[2]));
            }
        }
        return (int) Math.round(bounds.getWidth() + 20.0);
    }

    private AffineTransform creeazaTransformare(Rectangle2D bounds, double scara) {
        AffineTransform at = new AffineTransform();
        at.translate(10.0, 10.0);
        at.scale(scara, scara);
        at.translate(-bounds.getX(), -bounds.getY());
        return at;
    }

    private int[][] rasterizeazaTara(Path2D.Double contur, AffineTransform at, int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g2 = img.createGraphics();
        g2.setColor(Color.WHITE);
        g2.fill(at.createTransformedShape(contur));
        g2.dispose();

        int[][] matrice = new int[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                matrice[y][x] = ((img.getRGB(x, y) & 0xFF) > 128) ? 1 : 0;
            }
        }
        return matrice;
    }

    private Path2D.Double gasesteCelMaiLungContur(List<Path2D.Double> cai) {
        Path2D.Double celMaiLung = cai.get(0);
        double maxLungime = GeometrieSvg.calculeazaLungimeAproximativa(celMaiLung);
        for (int i = 1; i < cai.size(); i++) {
            double len = GeometrieSvg.calculeazaLungimeAproximativa(cai.get(i));
            if (len > maxLungime) {
                maxLungime = len;
                celMaiLung = cai.get(i);
            }
        }
        return celMaiLung;
    }

    private List<Path2D.Double> extrageCaiSvg(Document doc) {
        List<Path2D.Double> lista = new ArrayList<>();
        NodeList paths = doc.getElementsByTagName("path");
        for (int i = 0; i < paths.getLength(); i++) {
            Element el = (Element) paths.item(i);
            String d = el.getAttribute("d");
            if (!d.isEmpty()) {
                lista.add(parseazaPathD(d));
            }
        }
        return lista;
    }

    private Path2D.Double parseazaPathD(String d) {
        Path2D.Double path = new Path2D.Double();
        List<String> tokens = tokenizeaza(d);
        int i = 0;
        char cmd = 'M';
        double cx = 0, cy = 0, sx = 0, sy = 0;

        while (i < tokens.size()) {
            String t = tokens.get(i);
            if (Character.isLetter(t.charAt(0))) {
                cmd = t.charAt(0);
                i++;
                if (cmd == 'Z' || cmd == 'z') {
                    path.closePath();
                    cx = sx;
                    cy = sy;
                }
                continue;
            }

            switch (cmd) {
                case 'M':
                    cx = Double.parseDouble(tokens.get(i++));
                    cy = Double.parseDouble(tokens.get(i++));
                    path.moveTo(cx, cy);
                    sx = cx; sy = cy;
                    cmd = 'L';
                    break;
                case 'm':
                    cx += Double.parseDouble(tokens.get(i++));
                    cy += Double.parseDouble(tokens.get(i++));
                    path.moveTo(cx, cy);
                    sx = cx; sy = cy;
                    cmd = 'l';
                    break;
                case 'L':
                    cx = Double.parseDouble(tokens.get(i++));
                    cy = Double.parseDouble(tokens.get(i++));
                    path.lineTo(cx, cy);
                    break;
                case 'l':
                    cx += Double.parseDouble(tokens.get(i++));
                    cy += Double.parseDouble(tokens.get(i++));
                    path.lineTo(cx, cy);
                    break;
                case 'H':
                    cx = Double.parseDouble(tokens.get(i++));
                    path.lineTo(cx, cy);
                    break;
                case 'h':
                    cx += Double.parseDouble(tokens.get(i++));
                    path.lineTo(cx, cy);
                    break;
                case 'V':
                    cy = Double.parseDouble(tokens.get(i++));
                    path.lineTo(cx, cy);
                    break;
                case 'v':
                    cy += Double.parseDouble(tokens.get(i++));
                    path.lineTo(cx, cy);
                    break;
                case 'C':
                    double x1 = Double.parseDouble(tokens.get(i++)), y1 = Double.parseDouble(tokens.get(i++));
                    double x2 = Double.parseDouble(tokens.get(i++)), y2 = Double.parseDouble(tokens.get(i++));
                    cx = Double.parseDouble(tokens.get(i++)); cy = Double.parseDouble(tokens.get(i++));
                    path.curveTo(x1, y1, x2, y2, cx, cy);
                    break;
                case 'c':
                    double rx1 = cx + Double.parseDouble(tokens.get(i++)), ry1 = cy + Double.parseDouble(tokens.get(i++));
                    double rx2 = cx + Double.parseDouble(tokens.get(i++)), ry2 = cy + Double.parseDouble(tokens.get(i++));
                    cx += Double.parseDouble(tokens.get(i++)); cy += Double.parseDouble(tokens.get(i++));
                    path.curveTo(rx1, ry1, rx2, ry2, cx, cy);
                    break;
                default:
                    i++;
            }
        }
        return path;
    }

    private List<String> tokenizeaza(String d) {
        List<String> tokens = new ArrayList<>();
        Matcher m = TOKEN_PATTERN.matcher(d);
        while (m.find()) {
            tokens.add(m.group());
        }
        return tokens;
    }

    private List<Point> extrageOrase(Document doc, int[][] matriceTara, AffineTransform at) {
        List<Point> orase = new ArrayList<>();
        adaugaPuncteDinTag(doc, "circle", "cx", "cy", matriceTara, at, orase);
        adaugaPuncteDinTag(doc, "ellipse", "cx", "cy", matriceTara, at, orase);
        return orase;
    }

    private void adaugaPuncteDinTag(Document doc, String tag, String attrX, String attrY,
                                    int[][] matriceTara, AffineTransform at, List<Point> orase) {
        NodeList noduri = doc.getElementsByTagName(tag);
        int h = matriceTara.length, w = matriceTara[0].length;

        for (int i = 0; i < noduri.getLength(); i++) {
            Element el = (Element) noduri.item(i);
            String sx = el.getAttribute(attrX), sy = el.getAttribute(attrY);
            if (sx.isEmpty() || sy.isEmpty()) continue;

            Point2D ptBrut = aplicaTransformariLocale(el, Double.parseDouble(sx), Double.parseDouble(sy));
            Point2D pt = at.transform(ptBrut, null);
            int px = (int) Math.round(pt.getX());
            int py = (int) Math.round(pt.getY());

            // Dacă punctul este pe coastă (puțin în afara conturului), îl tragem pe cel mai apropiat pixel de uscat
            Point punctValid = gasesteCelMaiApropiatPixelInTara(matriceTara, px, py, 12);
            if (punctValid != null && GeometrieSvg.distantaMinimaPatrat(punctValid.x, punctValid.y, orase) > 9.0) {
                orase.add(punctValid);
            }
        }
    }

    private Point gasesteCelMaiApropiatPixelInTara(int[][] matriceTara, int startX, int startY, int razaMaxima) {
        int h = matriceTara.length, w = matriceTara[0].length;
        if (startX >= 0 && startX < w && startY >= 0 && startY < h && matriceTara[startY][startX] == 1) {
            return new Point(startX, startY);
        }

        Point celMaiApropiat = null;
        int distMinPatrat = razaMaxima * razaMaxima;

        for (int dy = -razaMaxima; dy <= razaMaxima; dy++) {
            for (int dx = -razaMaxima; dx <= razaMaxima; dx++) {
                int nx = startX + dx, ny = startY + dy;
                if (nx >= 0 && nx < w && ny >= 0 && ny < h && matriceTara[ny][nx] == 1) {
                    int d2 = dx * dx + dy * dy;
                    if (d2 <= distMinPatrat) {
                        distMinPatrat = d2;
                        celMaiApropiat = new Point(nx, ny);
                    }
                }
            }
        }
        return celMaiApropiat;
    }

    private Point2D aplicaTransformariLocale(Element el, double x, double y) {
        org.w3c.dom.Node curent = el;
        while (curent instanceof Element elem) {
            String tr = elem.getAttribute("transform");
            if (tr != null && tr.contains("translate")) {
                String valori = tr.substring(tr.indexOf('(') + 1, tr.indexOf(')')).trim();
                String[] parti = valori.split("[\\s,]+");
                x += Double.parseDouble(parti[0]);
                if (parti.length > 1) y += Double.parseDouble(parti[1]);
            }
            curent = curent.getParentNode();
        }
        return new Point2D.Double(x, y);
    }


}
