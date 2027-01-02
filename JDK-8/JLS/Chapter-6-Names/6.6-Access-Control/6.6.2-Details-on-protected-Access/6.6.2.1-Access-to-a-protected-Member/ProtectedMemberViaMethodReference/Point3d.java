package pmr2;

import java.util.function.Function;
import java.util.function.Supplier;
import pmr1.Point;

public class Point3d extends Point {
    public Point3d(int x) { this.x = x; }

    // E.Id(...) where the type of E is S (Point3d)
    public int directCall() { return this.getX(); }
    public int superCall() { return super.getX(); }
    public int paramCall(Point3d q) { return q.getX(); }
    // type of E is Point4d, a subclass of S
    public int subParamCall(Point4d r) { return r.getX(); }

    // T::Id where T is S; E::Id where type of E is S or a subclass of S
    static Function<Point3d, Integer> typeRef() { return Point3d::getX; }
    static Supplier<Integer> exprRef(Point3d q) { return q::getX; }
    static Supplier<Integer> subExprRef(Point4d r) { return r::getX; }
}
