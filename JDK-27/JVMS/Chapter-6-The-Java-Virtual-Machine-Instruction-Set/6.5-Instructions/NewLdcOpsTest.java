/*
 * @test
 * @summary JVMS 6.5: new on an interface or abstract class throws
 *          InstantiationError; new triggers <clinit> once before <init>;
 *          ldc of a missing class and anewarray of a missing element class
 *          throw NoClassDefFoundError at the use site; ldc pushes MethodType,
 *          MethodHandle and a dynamic constant (condy) with the expected
 *          values.
 * @compile NewLdcHelper.java
 * @compile NewLdcBootstrap.java
 * @compile NewLdcOps.jasm
 * @run main NewLdcOpsTest
 */

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;

public class NewLdcOpsTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface Throwing { void run() throws Throwable; }

    static Throwable caught(Throwing r) {
        try {
            r.run();
            return null;
        } catch (Throwable t) {
            return t;
        }
    }

    public static void main(String[] args) throws Throwable {
        Throwable t = caught(() -> NewLdcOps.newInterface());
        check(t instanceof InstantiationError, "new interface -> InstantiationError, got " + t);

        t = caught(() -> NewLdcOps.newAbstract());
        check(t instanceof InstantiationError, "new abstract class -> InstantiationError, got " + t);

        check(NewLdcOps.newInitTarget() == 11,
              "new ran <clinit> once before <init> (clinitCount=1, seenInInit=1)");
        check(NewLdcOps.newInitTarget() == 11, "second new does not re-run <clinit>");

        t = caught(() -> NewLdcOps.ldcMissingClass());
        check(t instanceof NoClassDefFoundError, "ldc missing class -> NoClassDefFoundError, got " + t);

        t = caught(() -> NewLdcOps.anewarrayMissing(3));
        check(t instanceof NoClassDefFoundError, "anewarray missing element class -> NoClassDefFoundError, got " + t);

        MethodType mt = NewLdcOps.ldcMethodType();
        check(mt.equals(MethodType.methodType(long.class, int.class, long.class)),
              "ldc MethodType (IJ)J, got " + mt);

        MethodHandle mh = NewLdcOps.ldcMethodHandle();
        check(mh.type().equals(MethodType.methodType(int.class, int.class, int.class)),
              "ldc MethodHandle type (II)I, got " + mh.type());
        check((int) mh.invokeExact(3, 7) == 7, "ldc MethodHandle invokes Math.max");

        check("hello:java.lang.String".equals(NewLdcOps.ldcCondy()),
              "ldc dynamic constant (condy) returns bootstrap result");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
