package ro.x13.harta.v1;

public class NodDijkstra implements Comparable<NodDijkstra> {
    public double cost;
    public int y, x, idx;

    public NodDijkstra(double cost, int y, int x, int idx) {
        this.cost = cost;
        this.y = y;
        this.x = x;
        this.idx = idx;
    }

    @Override
    public int compareTo(NodDijkstra other) {
        return Double.compare(this.cost, other.cost);
    }
}