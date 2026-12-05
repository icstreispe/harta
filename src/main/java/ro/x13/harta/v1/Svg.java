package ro.x13.harta.v1;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static ro.x13.harta.v1.Maths.calculeazaLungimeAproximativa;
import static ro.x13.harta.v1.Maths.distantaMinimaPatrat;


public class Svg {

    // Parser SVG pentru comenzi standard (M, L, H, V, C, Q, Z - absolute și relative)
    public static Path2D.Double parseSvgPath(String d) {
        Path2D.Double path = new Path2D.Double();
        Matcher m = Pattern.compile("([MmLlHhVvCcQqZz])|([-+]?[0-9]*\\.?[0-9]+(?:[eE][-+]?[0-9]+)?)").matcher(d);
        List<String> tokens = new ArrayList<>();
        while (m.find()) tokens.add(m.group());
        double curX = 0, curY = 0, startX = 0, startY = 0;
        char cmd = ' ';
        int i = 0;
        while (i < tokens.size()) {
            String t = tokens.get(i);
            if (Character.isLetter(t.charAt(0))) {
                cmd = t.charAt(0);
                i++;
                if (cmd == 'Z' || cmd == 'z') {
                    path.closePath();
                    curX = startX;
                    curY = startY;
                }
                continue;
            }
            switch (cmd) {
                case 'M':
                    curX = Double.parseDouble((String)tokens.get(i++));
                    curY = Double.parseDouble(tokens.get(i++));
                    path.moveTo(curX, curY);
                    startX = curX; startY = curY;
                    cmd = 'L';
                    break;
                case 'm':
                    curX += Double.parseDouble(tokens.get(i++));
                    curY += Double.parseDouble(tokens.get(i++));
                    path.moveTo(curX, curY);
                    startX = curX; startY = curY;
                    cmd = 'l';
                    break;
                case 'L':
                    curX = Double.parseDouble(tokens.get(i++));
                    curY = Double.parseDouble(tokens.get(i++));
                    path.lineTo(curX, curY);
                    break;
                case 'l':
                    curX += Double.parseDouble(tokens.get(i++));
                    curY += Double.parseDouble(tokens.get(i++));
                    path.lineTo(curX, curY);
                    break;
                case 'H':
                    curX = Double.parseDouble(tokens.get(i++));
                    path.lineTo(curX, curY);
                    break;
                case 'h':
                    curX += Double.parseDouble(tokens.get(i++));
                    path.lineTo(curX, curY);
                    break;
                case 'V':
                    curY = Double.parseDouble(tokens.get(i++));
                    path.lineTo(curX, curY);
                    break;
                case 'v':
                    curY += Double.parseDouble(tokens.get(i++));
                    path.lineTo(curX, curY);
                    break;
                case 'C':
                    double x1 = Double.parseDouble(tokens.get(i++)), y1 = Double.parseDouble(tokens.get(i++));
                    double x2 = Double.parseDouble(tokens.get(i++)), y2 = Double.parseDouble(tokens.get(i++));
                    curX = Double.parseDouble(tokens.get(i++)); curY = Double.parseDouble(tokens.get(i++));
                    path.curveTo(x1, y1, x2, y2, curX, curY);
                    break;
                case 'c':
                    double rx1 = curX + Double.parseDouble(tokens.get(i++)), ry1 = curY + Double.parseDouble(tokens.get(i++));
                    double rx2 = curX + Double.parseDouble(tokens.get(i++)), ry2 = curY + Double.parseDouble(tokens.get(i++));
                    curX += Double.parseDouble(tokens.get(i++)); curY += Double.parseDouble(tokens.get(i++));
                    path.curveTo(rx1, ry1, rx2, ry2, curX, curY);
                    break;
                case 'Q':
                    double qx1 = Double.parseDouble(tokens.get(i++)), qy1 = Double.parseDouble(tokens.get(i++));
                    curX = Double.parseDouble(tokens.get(i++)); curY = Double.parseDouble(tokens.get(i++));
                    path.quadTo(qx1, qy1, curX, curY);
                    break;
                case 'q':
                    double rqx1 = curX + Double.parseDouble(tokens.get(i++)), rqy1 = curY + Double.parseDouble(tokens.get(i++));
                    curX += Double.parseDouble(tokens.get(i++)); curY += Double.parseDouble(tokens.get(i++));
                    path.quadTo(rqx1, rqy1, curX, curY);
                    break;
                default:
                    i++;
            }
        }
        return path;
    }

    public static RezultatHarta incarcaHartaSiOraseDinSvg(String caleSvg, int latimeDorita) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(new File(caleSvg));
        doc.getDocumentElement().normalize();
        NodeList pathNodes = doc.getElementsByTagName("path");
        Path2D.Double conturPrincipal = null;
        double maxLungime = -1;
        for (int i = 0; i < pathNodes.getLength(); i++) {
            Element elem = (Element) pathNodes.item(i);
            Path2D.Double p = parseSvgPath(elem.getAttribute("d"));
            double lungime = calculeazaLungimeAproximativa(p);
            if (lungime > maxLungime) {
                maxLungime = lungime;
                conturPrincipal = p;
            }
        }
        if (conturPrincipal == null) throw new RuntimeException("Nu s-a găsit niciun  valid în SVG.");
        Rectangle2D bounds = conturPrincipal.getBounds2D();
        double minX = bounds.getMinX(), minY = bounds.getMinY();
        double maxX = bounds.getMaxX(), maxY = bounds.getMaxY();
        int margine = 10;
        double scara = (latimeDorita - 2.0 * margine) / (maxX - minX);
        int inaltimeDorita = (int) ((maxY - minY) * scara) + 2 * margine;
        AffineTransform transform = new AffineTransform();
        transform.translate(margine - minX * scara, margine - minY * scara);
        transform.scale(scara, scara);
        Shape poligonScalat = transform.createTransformedShape(conturPrincipal);
        int[][] hartaTara = new int[inaltimeDorita][latimeDorita];
        List<Point> puncteExt = new ArrayList<>();
        List<Point> puncteInt = new ArrayList<>();
        for (int y = 0; y < inaltimeDorita; y++) {
            for (int x = 0; x < latimeDorita; x++) {
                if (poligonScalat.contains(x + 0.5, y + 0.5)) {
                    hartaTara[y][x] = 1;
                    puncteInt.add(new Point(x, y));
                } else {
                    hartaTara[y][x] = 0;
                    puncteExt.add(new Point(x, y));
                }
            }
        }
        NodeList circleNodes = doc.getElementsByTagName("circle");
        List<Point> oraseValide = new ArrayList<>();
        for (int i = 0; i < circleNodes.getLength(); i++) {
            Element elem = (Element) circleNodes.item(i);
            double cx = Double.parseDouble(elem.getAttribute("cx").isEmpty() ? "0" : elem.getAttribute("cx"));
            double cy = Double.parseDouble(elem.getAttribute("cy").isEmpty() ? "0" : elem.getAttribute("cy"));
            int nx = (int) Math.round((cx - minX) * scara + margine);
            int ny = (int) Math.round((cy - minY) * scara + margine);
            double distLaExterior = distantaMinimaPatrat(nx, ny, puncteExt);
            boolean inInterior = (ny >= 0 && ny < inaltimeDorita && nx >= 0 && nx < latimeDorita && hartaTara[ny][nx] == 1);
            if (!inInterior || distLaExterior < 36) {
                final int targetX = nx, targetY = ny;
                puncteInt.sort(Comparator.comparingInt(p -> (p.x - targetX) * (p.x - targetX) + (p.y - targetY) * (p.y - targetY)));
                for (Point cand : puncteInt) {
                    if (distantaMinimaPatrat(cand.x, cand.y, puncteExt) >= 36) {
                        nx = cand.x; ny = cand.y;
                        break;
                    }
                }
            }
            oraseValide.add(new Point(nx, ny));
        }
        return new RezultatHarta(hartaTara, oraseValide);
    }

    // 1. PARSARE SVG ȘI EXTRAGERE ORAȘE
//    public static RezultatHarta incarcaHartaSiOraseDinSvg(String caleSvg, int latimeDorita) throws Exception {
//        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
//        DocumentBuilder builder = factory.newDocumentBuilder();
//        Document doc = builder.parse(new File(caleSvg));
//        doc.getDocumentElement().normalize();
//
//        // Găsim cel mai lung <path> (conturul țării)
//        NodeList pathNodes = doc.getElementsByTagName("path");
//        Path2D.Double conturPrincipal = null;
//        double maxLungime = -1;
//
//        for (int i = 0; i < pathNodes.getLength(); i++) {
//            Element elem = (Element) pathNodes.item(i);
//            String d = elem.getAttribute("d");
//            Path2D.Double p = parseSvgPath(d);
//            double lungime = calculeazaLungimeAproximativa(p);
//            if (lungime > maxLungime) {
//                maxLungime = lungime;
//                conturPrincipal = p;
//            }
//        }
//
//        if (conturPrincipal == null) {
//            throw new RuntimeException("Nu s-a găsit niciun <path> valid în SVG.");
//        }
//
//        Rectangle2D bounds = conturPrincipal.getBounds2D();
//        double minX = bounds.getMinX();
//        double minY = bounds.getMinY();
//        double maxX = bounds.getMaxX();
//        double maxY = bounds.getMaxY();
//
//        int margine = 10;
//        double scara = (latimeDorita - 2.0 * margine) / (maxX - minX);
//        int inaltimeDorita = (int) ((maxY - minY) * scara) + 2 * margine;
//
//        // Transformăm (scalăm și translatăm) poligonul
//        AffineTransform transform = new AffineTransform();
//        transform.translate(margine - minX * scara, margine - minY * scara);
//        transform.scale(scara, scara);
//        Shape poligonScalat = transform.createTransformedShape(conturPrincipal);
//
//        int[][] hartaTara = new int[inaltimeDorita][latimeDorita];
//        List<Point> puncteExt = new ArrayList<>();
//        List<Point> puncteInt = new ArrayList<>();
//
//        for (int y = 0; y < inaltimeDorita; y++) {
//            for (int x = 0; x < latimeDorita; x++) {
//                if (poligonScalat.contains(x + 0.5, y + 0.5)) {
//                    hartaTara[y][x] = 1;
//                    puncteInt.add(new Point(x, y));
//                } else {
//                    hartaTara[y][x] = 0;
//                    puncteExt.add(new Point(x, y));
//                }
//            }
//        }
//
//        // Extragem orașele din tag-urile <circle>
//        NodeList circleNodes = doc.getElementsByTagName("circle");
//        List<Point> oraseValide = new ArrayList<>();
//
//        for (int i = 0; i < circleNodes.getLength(); i++) {
//            Element elem = (Element) circleNodes.item(i);
//            double cx = Double.parseDouble(elem.getAttribute("cx").isEmpty() ? "0" : elem.getAttribute("cx"));
//            double cy = Double.parseDouble(elem.getAttribute("cy").isEmpty() ? "0" : elem.getAttribute("cy"));
//
//            int nx = (int) Math.round((cx - minX) * scara + margine);
//            int ny = (int) Math.round((cy - minY) * scara + margine);
//
//            double distLaExterior = distantaMinimaPatrat(nx, ny, puncteExt);
//            boolean inInterior = (ny >= 0 && ny < inaltimeDorita && nx >= 0 && nx < latimeDorita && hartaTara[ny][nx] == 1);
//
//            if (!inInterior || distLaExterior < 36) { // 6^2 = 36
//                final int targetX = nx;
//                final int targetY = ny;
//                puncteInt.sort(Comparator.comparingInt(p -> (p.x - targetX) * (p.x - targetX) + (p.y - targetY) * (p.y - targetY)));
//
//                for (Point cand : puncteInt) {
//                    if (distantaMinimaPatrat(cand.x, cand.y, puncteExt) >= 36) {
//                        nx = cand.x;
//                        ny = cand.y;
//                        break;
//                    }
//                }
//            }
//            oraseValide.add(new Point(nx, ny));
//        }
//
//        return new RezultatHarta(hartaTara, oraseValide);
//    }
}