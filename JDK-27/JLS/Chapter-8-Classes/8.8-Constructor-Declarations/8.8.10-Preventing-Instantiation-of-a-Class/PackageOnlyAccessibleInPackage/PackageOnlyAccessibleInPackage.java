/*
 * @test
 * @summary JLS 8.8.10: a public class whose only constructor has package access
 *          can be instantiated from code in the same package.
 * @compile just/PackageOnly.java PackageOnlyAccessibleInPackage.java
 * @run main just.PackageOnlyAccessibleInPackage
 */
package just;

public class PackageOnlyAccessibleInPackage {
    public static void main(String[] args) {
        PackageOnly p = new PackageOnly();
        if (p.justDesserts.length != 2) throw new AssertionError("in-package instantiation");
        System.out.println("PASS");
    }
}
