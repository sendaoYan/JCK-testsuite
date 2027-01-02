/*
 * @test
 * @summary JLS 8.1.1.4: local enum classes and local record classes are
 *          implicitly static, so their members can be used in a static
 *          context where no enclosing instance exists.
 * @run main LocalEnumImplicitlyStatic
 */

public class LocalEnumImplicitlyStatic {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    // Static context: no enclosing instance exists, yet the local enum's
    // implicit static members values() and valueOf are callable.
    static int countValues() {
        enum E { A, B }
        return E.values().length + E.valueOf("B").ordinal();
    }

    // Local record in a static context: can be instantiated and its accessor
    // called with no enclosing instance.
    static String describe() {
        record R(int x) { }
        return new R(7).x() + ":" + R.class.isMemberClass();
    }

    // Instance context: local enum works the same way.
    int instanceCount() {
        enum F { X, Y, Z }
        return F.values().length;
    }

    public static void main(String[] args) {
        check(countValues() == 3, "local enum values()/valueOf work in static context");
        check(describe().equals("7:false"), "local record usable in static context");
        check(new LocalEnumImplicitlyStatic().instanceCount() == 3,
              "local enum works in instance context");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
