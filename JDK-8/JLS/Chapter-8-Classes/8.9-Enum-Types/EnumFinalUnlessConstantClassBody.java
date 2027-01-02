/*
 * @test
 * @summary JLS 8.9 (Java SE 8): an enum declaration is implicitly final unless
 *          it contains at least one enum constant that has a class body.
 * @run main EnumFinalUnlessConstantClassBody
 */

import java.lang.reflect.Modifier;

public class EnumFinalUnlessConstantClassBody {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    enum Plain { A, B }

    enum WithBody {
        A { int f() { return 1; } },
        B;
        int f() { return 0; }
    }

    public static void main(String[] args) {
        check(Modifier.isFinal(Plain.class.getModifiers()), "plain enum is implicitly final");
        check(!Modifier.isFinal(WithBody.class.getModifiers()),
              "enum with constant class body is not final");
        check(WithBody.A.f() == 1, "constant class body overrides enum method");
        check(WithBody.B.f() == 0, "other constant uses enum method");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
