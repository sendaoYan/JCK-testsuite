/*
 * @test
 * @summary JLS 8.9.2 (Java SE 8): in an enum declaration, a constructor
 *          declaration with no access modifiers is private; an implicitly
 *          declared default constructor is private, has no source-level formal
 *          parameters, and has no throws clause. (javac 8 mirrors Enum by
 *          emitting String and int parameters in the default constructor, as
 *          permitted by JLS 8.9.2.)
 * @run main EnumConstructorImplicitlyPrivate
 */

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

public class EnumConstructorImplicitlyPrivate {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    enum WithCtor { A; WithCtor() {} }

    enum DefaultCtor { A, B }

    public static void main(String[] args) throws Exception {
        Constructor<?>[] c1 = WithCtor.class.getDeclaredConstructors();
        check(c1.length == 1, "one declared constructor in WithCtor");
        check(Modifier.isPrivate(c1[0].getModifiers()),
              "constructor with no access modifiers is private");
        check(c1[0].getExceptionTypes().length == 0, "constructor has no throws clause");

        Constructor<?>[] c2 = DefaultCtor.class.getDeclaredConstructors();
        check(c2.length == 1, "one implicitly declared default constructor");
        check(Modifier.isPrivate(c2[0].getModifiers()), "default constructor is private");
        check(c2[0].getExceptionTypes().length == 0, "default constructor has no throws clause");
        check(DefaultCtor.values().length == 2, "constants instantiate default constructor with no source-level arguments");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
