/*
 * @test
 * @summary JLS 8.4.8.1 / 8.4.8.3: a public method inherited from a superclass in
 *          another package may be overridden with public access, and dynamic
 *          dispatch selects the override through the superclass type.
 * @compile a/A.java PublicOverride.java
 * @run main b.PublicOverride
 */
package b;

public class PublicOverride extends a.A {
    static boolean overridden;
    @Override public void m() { overridden = true; }

    public static void main(String[] args) {
        PublicOverride p = new PublicOverride();
        a.A ref = p;
        ref.m();
        if (!overridden) throw new AssertionError("override not dispatched");
        System.out.println("PASS");
    }
}
