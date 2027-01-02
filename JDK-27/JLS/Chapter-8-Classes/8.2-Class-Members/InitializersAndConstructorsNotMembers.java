/*
 * @test
 * @summary JLS 8.2: constructors, static initializers, and instance
 *          initializers are not members of a class; they do not appear among
 *          the class's declared fields or methods.
 * @run main InitializersAndConstructorsNotMembers
 */
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

class OnlyInitializers {
    static { System.out.print(""); }
    { System.out.print(""); }
    OnlyInitializers() {}
    OnlyInitializers(int i) {}
}

class WithInit {
    static int staticRuns;
    static { staticRuns++; }
    int instanceRuns;
    { instanceRuns++; }
}

public class InitializersAndConstructorsNotMembers {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) {
        Method[] methods = OnlyInitializers.class.getDeclaredMethods();
        Field[] fields = OnlyInitializers.class.getDeclaredFields();
        Constructor<?>[] ctors = OnlyInitializers.class.getDeclaredConstructors();
        check(methods.length == 0, "initializers are not methods: " + methods.length);
        check(fields.length == 0, "initializers are not fields: " + fields.length);
        check(ctors.length == 2, "constructors are not methods: " + ctors.length);

        WithInit w = new WithInit();
        check(WithInit.staticRuns == 1 && w.instanceRuns == 1,
              "initializers still run when constructing");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
