/*
 * @test
 * @summary JLS 8.8.10 (Example 8.8.10-1): a public class whose only constructor
 *          has package access can be instantiated within the package in which
 *          it is declared.
 * @compile just/PackageOnly.java PackageOnlyAccessibleInPackage.java
 * @run main just.PackageOnlyAccessibleInPackage
 */

package just;

public class PackageOnlyAccessibleInPackage {
    public static void main(String[] args) {
        PackageOnly p = new PackageOnly();
        if (p.justDesserts.length != 2) throw new AssertionError("in-package instantiation");
        if (!"cheesecake".equals(p.justDesserts[0])) throw new AssertionError("field value");
        System.out.println("PASS");
    }
}
