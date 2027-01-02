/*
 * @test
 * @summary JLS 15.8.3 (Java SE 8): the keyword this may be used in the body of
 *          a default method of an interface; the type of this is the interface
 *          type, and at run time it denotes the object for which the default
 *          method was invoked (an instance of the implementing class).
 * @run main ThisInDefaultMethod
 */

public class ThisInDefaultMethod {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface I {
        default I self() {
            return this;   // type of this is I
        }

        default String name() {
            return this.getClass().getName();
        }
    }

    static class C implements I { }

    public static void main(String[] args) {
        I c = new C();
        check(c.self() == c, "this in default method denotes the receiver object");
        check(c.name().equals("ThisInDefaultMethod$C"),
              "this.getClass() in default method is the implementing class");
        check(c.name().endsWith("$C"), "runtime class of this is a subtype of I");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
