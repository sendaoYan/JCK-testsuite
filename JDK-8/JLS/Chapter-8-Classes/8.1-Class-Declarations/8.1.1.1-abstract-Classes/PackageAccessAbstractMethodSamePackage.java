/*
 * @test
 * @summary JLS 8.1.1.1 (Java SE 8): a subclass in the same package as a class
 *          declaring a package-access abstract method overrides that method and
 *          is a normal (non-abstract) class.
 * @compile AbsP.java PackageAccessAbstractMethodSamePackage.java
 * @run main a.PackageAccessAbstractMethodSamePackage
 */
package a;

public class PackageAccessAbstractMethodSamePackage extends AbsP {
    void m() { }
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }
    public static void main(String[] args) throws Exception {
        AbsP p = new PackageAccessAbstractMethodSamePackage();
        p.m();
        check(!java.lang.reflect.Modifier.isPublic(
                AbsP.class.getDeclaredMethod("m").getModifiers()),
              "AbsP.m has package access");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
