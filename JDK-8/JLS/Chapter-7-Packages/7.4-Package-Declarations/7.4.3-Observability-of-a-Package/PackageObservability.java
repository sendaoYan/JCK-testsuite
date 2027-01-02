/*
 * @test
 * @summary JLS 7.4.3 (Java SE 8): a package is observable iff a compilation
 *          unit declaring it is observable or a subpackage is observable; java,
 *          java.lang and java.io are always observable. Only p/sub/C.java is
 *          supplied (no compilation unit declares package p), yet p.sub.C is
 *          observable and p is observable through its observable subpackage;
 *          java.io.Serializable is observable without any import.
 * @compile p/sub/C.java PackageObservability.java
 * @run main PackageObservability
 */

public class PackageObservability {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        java.io.Serializable s = new java.io.File("observable");
        java.lang.Object o = new java.lang.Object();
        check(p.sub.C.k == 42, "p.sub.C observable and p observable via observable subpackage");
        check(o.getClass().getName().equals("java.lang.Object"), "java.lang always observable");
        check(java.io.Serializable.class.getName().equals("java.io.Serializable"),
              "java.io.Serializable observable without import");
        check(s.getClass().getName().equals("java.io.File"), "fully qualified java.io type usable without import");
        Package jl = Package.getPackage("java.lang");
        Package jio = Package.getPackage("java.io");
        check(jl != null, "Package.getPackage(java.lang) is non-null");
        check(jio != null, "Package.getPackage(java.io) is non-null");
        check(p.sub.C.class.getPackage().getName().equals("p.sub"),
              "p.sub Package object present after class load");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
