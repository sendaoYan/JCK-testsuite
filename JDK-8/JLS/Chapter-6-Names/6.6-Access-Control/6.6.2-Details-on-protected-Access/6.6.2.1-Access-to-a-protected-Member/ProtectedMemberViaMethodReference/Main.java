/*
 * @test
 * @summary JLS 6.6.2.1 (Java SE 8): a protected instance member is accessible
 *          from a subclass S in another package by a qualified name Q.Id, a
 *          method reference Q::Id or E::Id, a field access E.Id, or a method
 *          invocation E.Id(...) when the type of Q/E is S or a subclass of S,
 *          and by T::Id when T is S or a subclass of S.
 * @compile Point.java Point3d.java Point4d.java Main.java
 * @run main pmr2.Main
 */

package pmr2;

public class Main {
    static int passed = 0;
    static void check(boolean c, String w) { if (c) passed++; else throw new AssertionError(w); }

    public static void main(String[] args) {
        Point3d q = new Point3d(5);
        Point4d r = new Point4d(6);
        check(q.directCall() == 5, "this.getX()");
        check(q.superCall() == 5, "super.getX()");
        check(q.paramCall(q) == 5, "E.Id() with E of type S");
        check(q.subParamCall(r) == 6, "E.Id() with E of a subclass of S");
        check(Point3d.typeRef().apply(q) == 5, "T::Id with T = S");
        check(Point3d.exprRef(q).get() == 5, "E::Id with E of type S");
        check(Point3d.subExprRef(r).get() == 6, "E::Id with E of a subclass of S");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
