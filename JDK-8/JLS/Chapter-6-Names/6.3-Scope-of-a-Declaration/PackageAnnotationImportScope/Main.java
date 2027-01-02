/*
 * @test
 * @summary JLS 6.3 (Java SE 8): the scope of a type imported by a single-type-
 *          import declaration is all type declarations in the compilation unit
 *          as well as any annotations on the package declaration, so an import
 *          after the package declaration makes the Ann annotation usable on it.
 * @compile Ann.java package-info.java Main.java
 * @run main q.Main
 */

package q;

import ann.Ann;

public class Main {
    public static void main(String[] args) {
        Ann a = Main.class.getPackage().getAnnotation(Ann.class);
        if (a == null) throw new AssertionError("package annotation missing");
        if (!"pkg".equals(a.value())) throw new AssertionError("value=" + a.value());
        System.out.println("PASS");
    }
}
