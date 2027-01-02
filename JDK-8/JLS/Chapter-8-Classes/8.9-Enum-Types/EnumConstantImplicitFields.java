/*
 * @test
 * @summary JLS 8.9.1 / 8.9.3 (Java SE 8): for each enum constant c, the enum
 *          type has an implicitly declared public static final field of type E
 *          initialized with c; == may compare enum constants.
 * @run main EnumConstantImplicitFields
 */

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

public class EnumConstantImplicitFields {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    enum E { A, B }

    public static void main(String[] args) throws Exception {
        Field fa = E.class.getField("A");
        check(Modifier.isPublic(fa.getModifiers()), "constant field A is public");
        check(Modifier.isStatic(fa.getModifiers()), "constant field A is static");
        check(Modifier.isFinal(fa.getModifiers()), "constant field A is final");
        check(fa.getType() == E.class, "constant field A has type E");
        check(fa.get(null) == E.A, "constant field A is initialized with E.A");
        Field fb = E.class.getField("B");
        check(fb.get(null) == E.B, "constant field B is initialized with E.B");

        check(E.A == E.valueOf("A"), "== compares constant with valueOf result");
        check(E.A == E.values()[0], "== compares constant with values() element");
        check(E.A != E.B, "distinct constants are not ==");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
