/*
 * @test
 * @summary JLS 8.4.8.1 (Java SE 8): a package-access method declared in another
 *          package is not inherited and not overridden by a subclass method
 *          with the same signature, so that method may declare unrelated
 *          checked exceptions; in the same package the method is overridden.
 * @compile AccessBase.java SamePackageOverride.java OtherPackageMethod.java PackageAccessOverrideAcrossPackages.java
 * @run main PackageAccessOverrideAcrossPackages
 */
public class PackageAccessOverrideAcrossPackages {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }
    public static void main(String[] args) throws Exception {
        p2.OtherPackageMethod o = new p2.OtherPackageMethod();
        boolean threw = false;
        try {
            o.m();
        } catch (java.io.IOException expected) {
            threw = true;
        }
        check(threw, "cross-package method declares and throws its own IOException");
        java.lang.reflect.Method am = Class.forName("p1.AccessBase").getDeclaredMethod("m");
        check(!java.lang.reflect.Modifier.isPublic(am.getModifiers()),
              "AccessBase.m has package access");
        java.lang.reflect.Method sm = Class.forName("p1.SamePackageOverride").getDeclaredMethod("m");
        check(java.lang.reflect.Modifier.isPublic(sm.getModifiers()),
              "SamePackageOverride.m is a public overriding method");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
