/*
 * @test
 * @summary JLS 13.1: the formal parameter name of the valueOf method implicitly
 *          declared in an enum class is declared implicitly in source code and
 *          must be marked as mandated (reflected as Parameter.isImplicit()).
 * @run main EnumValueOfParamMandated
 */

import java.lang.reflect.Method;
public class EnumValueOfParamMandated {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        Method valueOf = E.class.getDeclaredMethod("valueOf", String.class);
        check(valueOf.getParameterCount() == 1, "valueOf has one parameter");
        check(valueOf.getParameters()[0].isImplicit(),
                "valueOf parameter is mandated/implicit: " + valueOf.getParameters()[0]);
        System.out.println("PASS (" + passed + " assertions)");
    }

    enum E { A, B }
}
