/*
 * @test
 * @summary JLS 13.1: the formal parameters of a compact constructor of a record class
 *          are declared implicitly in source code and must be marked as mandated
 *          (reflected as Parameter.isImplicit()); parameters of an explicitly
 *          declared canonical constructor are not implicitly declared.
 * @run main RecordCompactConstructorParamsMandated
 */

import java.lang.reflect.Constructor;
import java.lang.reflect.Parameter;
public class RecordCompactConstructorParamsMandated {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        Constructor<?> compact = R.class.getDeclaredConstructor(int.class, int.class);
        Parameter[] params = compact.getParameters();
        check(params.length == 2, "compact constructor has two parameters: " + compact);
        for (Parameter p : params) {
            check(p.isImplicit(), "compact constructor parameter is mandated: " + p);
        }
        Constructor<?> explicit = Explicit.class.getDeclaredConstructor(int.class);
        check(!explicit.getParameters()[0].isImplicit(),
                "explicit canonical constructor parameter is not mandated");
        System.out.println("PASS (" + passed + " assertions)");
    }

    record R(int a, int b) { R { } }
    record Explicit(int a) { Explicit(int a) { this.a = a; } }
}
