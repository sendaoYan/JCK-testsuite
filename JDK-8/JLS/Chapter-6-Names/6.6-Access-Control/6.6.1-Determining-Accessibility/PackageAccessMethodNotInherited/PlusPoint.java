package mpnt;

public class PlusPoint extends pnt.Point {
    public int moveCalls = 0;
    public void move(int dx, int dy) { moveCalls++; }
}
