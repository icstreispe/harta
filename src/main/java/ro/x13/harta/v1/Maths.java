package ro.x13.harta.v1;

import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.geom.PathIterator;
import java.util.List;

public class Maths {

    public static double distantaMinimaPatrat(int x, int y, List<Point> puncte) {
        double min = Double.POSITIVE_INFINITY;
        for (Point p : puncte) {
            double d = (p.x - x) * (p.x - x) + (p.y - y) * (p.y - y);
            if (d < min) min = d;
        }
        return min;
    }

    public static double calculeazaLungimeAproximativa(Path2D.Double path) {
        PathIterator it = path.getPathIterator(null, 0.5);
        double[] coords = new double[6];
        double prevX = 0, prevY = 0, len = 0;
        while (!it.isDone()) {
            int type = it.currentSegment(coords);
            if (type == PathIterator.SEG_MOVETO) {
                prevX = coords[0]; prevY = coords[1];
            } else if (type == PathIterator.SEG_LINETO) {
                len += Math.hypot(coords[0] - prevX, coords[1] - prevY);
                prevX = coords[0]; prevY = coords[1];
            }
            it.next();
        }
        return len;
    }

//    private static double calculeazaLungimeAproximativa(Path2D.Double path) {
//        PathIterator it = path.getPathIterator(null, 0.5);
//        double[] coords = new double[6];
//        double prevX = 0, prevY = 0, len = 0;
//        while (!it.isDone()) {
//            int type = it.currentSegment(coords);
//            if (type == PathIterator.SEG_MOVETO) { prevX = coords[0]; prevY = coords[1]; }
//            else if (type == PathIterator.SEG_LINETO) { len += Maths.hypot(coords[0] - prevX, coords[1] - prevY); prevX = coords[0]; prevY = coords[1]; }
//            it.next();
//        }
//        return len;
//    }
}
