/*
 * @test
 * @summary JLS 4.9: an intersection type may combine interfaces, e.g.
 *          (Serializable & Comparable<?>); its values are values of all
 *          constituent types.
 * @run main IntersectionTypeCastToInterfaces
 */

import java.io.Serializable;

public class IntersectionTypeCastToInterfaces {
    public static void main(String[] args) {
        Object o = "abc";
        Serializable s = (Serializable & Comparable<?>) o;
        if (!s.equals("abc")) throw new AssertionError("intersection cast value");
        if (!(s instanceof Comparable)) throw new AssertionError("Comparable");
        System.out.println("PASS");
    }
}
