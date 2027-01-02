package morepoints;

public class PlusPoint extends points.Point {
    public void move(int dx, int dy) {
        super.move(dx, dy);   // error: move(int,int) has package access in Point
        moveAlso(dx, dy);
    }
}
