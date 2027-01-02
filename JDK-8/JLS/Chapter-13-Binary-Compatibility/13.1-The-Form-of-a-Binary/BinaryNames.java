/*
 * @test
 * @summary JLS 13.1 (Java SE 8, item 1): the binary name of a member type is the
 *          enclosing binary name, '$' and the simple name; a local class is enclosing
 *          binary name, '$', digits, then simple name; an anonymous class is enclosing
 *          binary name, '$' and digits; type variables of generic classes and methods
 *          keep their simple names in the type parameter metadata.
 * @run main BinaryNames
 */

import java.lang.reflect.Method;

public class BinaryNames {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }


    static class Inner { }

    static class Generic<T> {
        <U> U id(U u) { return u; }
    }

    static String localClassName() {
        class Local { }
        return Local.class.getName();
    }

    public static void main(String[] args) throws Exception {
        String local = localClassName();
        check(local.matches("BinaryNames\\$\\d+Local"), "local class binary name: " + local);

        Runnable r = new Runnable() { public void run() {} };
        String anon = r.getClass().getName();
        check(anon.matches("BinaryNames\\$\\d+"), "anonymous class binary name: " + anon);

        check(Inner.class.getName().equals("BinaryNames$Inner"),
                "member type binary name: " + Inner.class.getName());

        check(Generic.class.getName().equals("BinaryNames$Generic"),
                "generic class binary name: " + Generic.class.getName());
        check(Generic.class.getTypeParameters().length == 1
                && Generic.class.getTypeParameters()[0].getName().equals("T"),
                "class type variable simple name is T");

        java.lang.reflect.Method m = Generic.class.getDeclaredMethod("id", Object.class);
        check(m.getTypeParameters().length == 1
                && m.getTypeParameters()[0].getName().equals("U"),
                "method type variable simple name is U");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
