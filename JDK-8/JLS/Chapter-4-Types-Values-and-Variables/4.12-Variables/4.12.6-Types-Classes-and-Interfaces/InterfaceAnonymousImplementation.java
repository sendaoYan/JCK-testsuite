/*
 * @test
 * @summary JLS 4.12.6 (Java SE 8): there are no instances of interfaces, but
 *          a variable of an interface type can reference an instance of a
 *          class that implements it, including an anonymous class; new
 *          Colorable() { ... } is legal while new Colorable() is not.
 * @run main InterfaceAnonymousImplementation
 */

interface Colorable {
    void setColor(byte r, byte g, byte b);
}

class ColoredPoint implements Colorable {
    byte r, g, b;
    public void setColor(byte rv, byte gv, byte bv) { r = rv; g = gv; b = bv; }
}

public class InterfaceAnonymousImplementation {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        Colorable named = new ColoredPoint();
        named.setColor((byte) 1, (byte) 2, (byte) 3);
        check(((ColoredPoint) named).r == 1, "named implementation");

        final byte[] captured = new byte[3];
        Colorable anon = new Colorable() {
            public void setColor(byte rv, byte gv, byte bv) {
                captured[0] = rv; captured[1] = gv; captured[2] = bv;
            }
        };
        anon.setColor((byte) 4, (byte) 5, (byte) 6);
        check(captured[0] == 4 && captured[1] == 5 && captured[2] == 6,
                "anonymous class implements interface");
        check(anon instanceof Colorable, "anonymous instance is Colorable");
        check(!anon.getClass().isInterface(), "anonymous instance has a class");
        check(Colorable.class.isInterface(), "Colorable is an interface");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
