/*
 * @test
 * @summary JVMS 4.10.1.5: abstract and native methods are type safe only if
 *          they do not override a final method, and a method with code may
 *          not override a final method either; private and static methods
 *          never override other methods, so a same-named private or static
 *          method in a subclass is accepted.
 * @compile FinalBase.java FinalOverrideConcrete.jasm FinalOverrideAbstract.jasm FinalOverrideNative.jasm FinalOverridePrivate.jasm FinalOverrideStatic.jasm
 * @run main FinalMethodOverrideTest
 */

import java.lang.reflect.Modifier;

public class FinalMethodOverrideTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void expectVerify(String name, String msgPart) throws Exception {
        try {
            Class.forName(name);
            throw new AssertionError(name + ": no VerifyError thrown");
        } catch (VerifyError e) {
            passed++;
            if (e.getMessage() != null) {
                check(e.getMessage().contains(msgPart),
                        name + " message contains '" + msgPart + "', got: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) throws Exception {
        check(Modifier.isFinal(FinalBase.class.getDeclaredMethod("m").getModifiers()),
                "FinalBase.m is final");

        expectVerify("FinalOverrideConcrete", "overrides final method m.()V");
        expectVerify("FinalOverrideAbstract", "overrides final method m.()V");
        expectVerify("FinalOverrideNative", "overrides final method m.()V");

        // private and static methods are orthogonal to overriding.
        check(Class.forName("FinalOverridePrivate") != null,
                "private method with same name as final method loads");
        check(Class.forName("FinalOverrideStatic") != null,
                "static method with same name as final method loads");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
