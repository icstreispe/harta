package ro.x13.harta.v2.io;

import lombok.experimental.UtilityClass;

import java.awt.Point;
import java.awt.geom.Path2D;
import java.awt.geom.PathIterator;
import java.util.List;

@UtilityClass
public class GeometrieSvg {

    public double distantaMinimaPatrat(int x, int y, List<Point> puncte) {
        double min = Double.POSITIVE_INFINITY;
        for (Point p : puncte) {
            double d = (p.x - x) * (p.x - x) + (p.y - y) * (p.y - y);
            if (d < min) min = d;
        }
        return min;
    }

    public double calculeazaLungimeAproximativa(Path2D.Double path) {
        PathIterator it = path.getPathIterator(null, 0.5);
        double[] coords = new double[6];
        double prevX = 0, prevY = 0, lungime = 0;

        while (!it.isDone()) {
            int tip = it.currentSegment(coords);
            if (tip == PathIterator.SEG_MOVETO) {
                prevX = coords[0];
                prevY = coords[1];
            } else if (tip == PathIterator.SEG_LINETO) {
                lungime += Math.hypot(coords[0] - prevX, coords[1] - prevY);
                prevX = coords[0];
                prevY = coords[1];
            }
            it.next();
        }
        return lungime;
    }
}
