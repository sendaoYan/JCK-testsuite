/*
 * @test
 * @summary JLS 6.7 (Java SE 8): the fully qualified name / canonical name of
 *          an array type is the component's name followed by "[]"; a member
 *          class has a canonical name iff its declaring class has one, and
 *          Example 6.7-2: p.O2.I has binary name p.O1$I and canonical name
 *          p.O1.I (p.O1.I is canonical, p.O2.I is only fully qualified).
 * @compile O1.java O2.java Point.java ArrayAndInheritedCanonicalNames.java
 * @run main ArrayAndInheritedCanonicalNames
 */

public class ArrayAndInheritedCanonicalNames {
    static int passed = 0;
    static void check(boolean c, String w) { if (c) passed++; else throw new AssertionError(w); }

    static class Inner { }

    public static void main(String[] args) throws Exception {
        check(double[].class.getCanonicalName().equals("double[]"), "double[] canonical name");
        check(double[].class.getName().equals("[D"), "double[] binary name");
        check(String[][].class.getCanonicalName().equals("java.lang.String[][]"),
              "String[][] canonical name");
        check(String[][].class.getName().equals("[[Ljava.lang.String;"),
              "String[][] binary name");

        // Example 6.7-2
        check(p.O2.I.class.getName().equals("p.O1$I"), "p.O2.I binary name is p.O1$I");
        check(p.O2.I.class.getCanonicalName().equals("p.O1.I"), "p.O2.I canonical name is p.O1.I");
        check(p.O1.I.class.getCanonicalName().equals("p.O1.I"), "p.O1.I canonical name");
        check(p.O2.I.class == Class.forName("p.O1$I"), "p.O2.I and p.O1.I denote the same class");

        // package points: Point and Point[]
        check(points.Point.class.getCanonicalName().equals("points.Point"), "points.Point");
        check(points.Point[].class.getCanonicalName().equals("points.Point[]"),
              "points.Point[] canonical name");
        check(points.Point[].class.getName().equals("[Lpoints.Point;"),
              "points.Point[] binary name");
        check(points.Point[][].class.getCanonicalName().equals("points.Point[][]"),
              "points.Point[][] canonical name");

        // array of a member class
        check(Inner[].class.getCanonicalName().equals("ArrayAndInheritedCanonicalNames.Inner[]"),
              "Inner[] canonical name");

        // array of a local class has no canonical name
        class Local { }
        check(Local[].class.getCanonicalName() == null, "Local[] has no canonical name");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
