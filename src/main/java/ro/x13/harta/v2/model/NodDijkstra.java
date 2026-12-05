package ro.x13.harta.v2.model;

import lombok.Value;

@Value
public class NodDijkstra implements Comparable<NodDijkstra> {
    double cost;
    int y;
    int x;
    int indexOras;

    @Override
    public int compareTo(NodDijkstra altul) {
        return Double.compare(this.cost, altul.cost);
    }
}
