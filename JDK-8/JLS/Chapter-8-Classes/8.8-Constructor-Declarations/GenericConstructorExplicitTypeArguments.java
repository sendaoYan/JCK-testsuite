/*
 * @test
 * @summary JLS 8.8.4 (Java SE 8): a constructor may be generic independently of
 *          whether its class is generic, and type arguments may be supplied
 *          explicitly at the invocation.
 * @run main GenericConstructorExplicitTypeArguments
 */

public class GenericConstructorExplicitTypeArguments {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class NG {
        Object v;
        <T> NG(T t) { v = t; }
    }

    static class G<T> {
        T v;
        G(T t) { v = t; }
    }

    public static void main(String[] args) {
        NG inferred = new NG("inferred");
        check("inferred".equals(inferred.v), "type argument inferred for generic constructor of non-generic class");
        NG explicit = new <String> NG("explicit");
        check("explicit".equals(explicit.v), "explicit type argument on generic constructor of non-generic class");
        G<String> g = new G<String>("g");
        check("g".equals(g.v), "constructor uses class type parameter");
        G<Integer> gi = new <Integer> G<Integer>(42);
        check(Integer.valueOf(42).equals(gi.v), "explicit type argument on generic constructor of generic class");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
