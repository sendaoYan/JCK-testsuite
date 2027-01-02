/*
 * @test
 * @summary JLS 14.4.1 (Example 14.4.1-1): the type of a local variable
 *          declared with var initialized by an intersection cast is the
 *          intersection type.
 * @run main VarIntersectionType
 */

public class VarIntersectionType {
    public static void main(String[] args) {
        var e = (CharSequence & Comparable<String>) "x";
        CharSequence cs = e;
        if (!"x".equals(cs.toString())) throw new AssertionError("cs");
        if (e.compareTo("y") >= 0) throw new AssertionError("compareTo");
        System.out.println("PASS");
    }
}
