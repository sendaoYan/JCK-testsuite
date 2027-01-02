/*
 * @test
 * @summary JLS 9.4 (Java SE 8): a method in an interface may be generic; its
 *          type parameters are independent of any type parameters of the
 *          interface and are inferred or supplied at each invocation.
 * @run main InterfaceGenericMethod
 */

public class InterfaceGenericMethod {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface I {
        <T> T identity(T t);
        default <T> String describe(T t) {
            return t.getClass().getSimpleName() + ":" + t;
        }
    }

    static class Impl implements I {
        public <T> T identity(T t) { return t; }
    }

    public static void main(String[] args) {
        I i = new Impl();
        String s = i.identity("hello");
        Integer n = i.identity(Integer.valueOf(42));
        check(s.equals("hello"), "generic interface method inferred String");
        check(n == 42, "generic interface method inferred Integer");
        check(i.describe("x").equals("String:x"), "generic default method in interface");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
