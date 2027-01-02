/*
 * @test
 * @summary JLS 15.9.5 (Java SE 8): an anonymous class is an expression that
 *          instantiates a subclass; it is implicitly final, is an inner class
 *          (not a member class), and can capture effectively final locals.
 * @run main AnonymousClassTest
 */

public class AnonymousClassTest {
    interface G { int get(); }

    public static void main(String[] args) {
        final int x = 10;
        G g = new G() {
            public int get() { return x; }
        };
        if (g.get() != 10) throw new AssertionError("anonymous class captures local");
        Class<?> anon = g.getClass();
        if (!anon.isAnonymousClass()) throw new AssertionError("instance is an anonymous class");
        if (anon.isMemberClass()) throw new AssertionError("anonymous class is not a member class");
        if (anon.getEnclosingClass() != AnonymousClassTest.class)
            throw new AssertionError("anonymous class is enclosed by the declaring class");
        if (java.lang.reflect.Modifier.isAbstract(anon.getModifiers()))
            throw new AssertionError("anonymous class is never abstract");
        System.out.println("PASS");
    }
}
