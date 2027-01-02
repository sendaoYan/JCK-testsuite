/*
 * @test
 * @summary JLS 15.12.2.5: the advanced most-specific rules. For variable
 *          arity methods the (k+1)th variable arity parameter type breaks a
 *          tie when m2 has k+1 parameters. For an explicitly typed lambda a
 *          functional interface with a more specific return type is chosen.
 *          When two override-equivalent default methods are maximally
 *          specific, the one whose signature is a subsignature of the other
 *          with the same return type is preferred. The throws clause of the
 *          most specific method is derived from all maximally specific
 *          declarations.
 * @run main MostSpecificAdvancedRules
 */

import java.io.IOException;

public class MostSpecificAdvancedRules {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // k+1 varargs rule: both applicable by variable arity for m(1), k = 1,
    // the second method has k+1 parameters and the (k+1)th variable arity
    // parameter type of the first (String) is a subtype of Object.
    static String va(int x, String... xs)  { return "int,String..."; }
    static String va(int x, Object... xs)  { return "int,Object..."; }

    // Functional interface rule: unrelated interfaces, same parameter types,
    // String result is a subtype of Object result.
    interface A { String m(String s); }
    interface B { Object m(String s); }
    static String fi(A a) { return "A"; }
    static String fi(B b) { return "B"; }

    // Override-equivalent default methods: I2's signature is a subsignature
    // of I1's and has the same return type, so I2 is preferred.
    interface I1 { default String dm() { return "I1"; } }
    interface I2 extends I1 { default String dm() { return "I2"; } }
    static class DefaultImpl implements I1, I2 { }

    // Derived throws: Exception and IOException intersect to IOException.
    interface T1 { void tm() throws Exception; }
    interface T2 { void tm() throws IOException; }
    static abstract class ThrowsBase implements T1, T2 {
        void call() throws IOException { tm(); }
    }
    static class ThrowsImpl extends ThrowsBase {
        public void tm() throws IOException { }
    }

    public static void main(String[] args) {
        check(va(1).equals("int,String..."),
                "k+1 varargs rule picks (int, String...) over (int, Object...)");
        check(fi((String s) -> s).equals("A"),
                "functional interface with more specific return type wins");
        check(new DefaultImpl().dm().equals("I2"),
                "preferred default method I2 chosen");
        boolean derivedThrowsOk = false;
        try {
            new ThrowsImpl().call();
            derivedThrowsOk = true;
        } catch (IOException e) {
            throw new AssertionError("unexpected IOException");
        }
        check(derivedThrowsOk, "derived throws clause is IOException");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
