/*
 * @test
 * @summary JLS 6.5.6.2 Example 6.5.6.2-2 (Java SE 8): a class variable is
 *          qualified by the non-generic type name Foo, so Foo.classVar = 91
 *          is legal and causes no unchecked warnings. Also covers a non-final
 *          static field via a type name and an instance field via an
 *          expression name.
 * @compile -Xlint:unchecked -Werror QualifiedExpressionNameMutable.java
 * @run main QualifiedExpressionNameMutable
 */

class Foo<T> {
    public static int classVar = 42;
}

class Point {
    int x, y;
    static int nPoints;
}

public class QualifiedExpressionNameMutable {
    static int passed = 0;
    static void check(boolean c, String w) { if (c) passed++; else throw new AssertionError(w); }

    public static void main(String[] args) {
        Foo.classVar = 91;
        check(Foo.classVar == 91, "Foo.classVar assignment via non-generic type name");
        Point p = new Point();
        p.x = 5;
        check(p.x == 5, "instance field via expression name");
        Point.nPoints = 3;
        check(Point.nPoints == 3, "static non-final field via type name");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
