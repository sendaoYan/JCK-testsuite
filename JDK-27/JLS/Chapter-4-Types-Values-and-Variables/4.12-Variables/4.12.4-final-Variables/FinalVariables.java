/*
 * @test
 * @summary JLS 4.12.4: a final variable may only be assigned to once. A final
 *          variable holding a reference still allows the referenced object's
 *          state to change, but the variable always refers to the same object.
 *          Some variables are implicitly final (interface fields, resources of
 *          try-with-resources, multi-catch exception parameters).
 * @run main FinalVariables
 */

class Mutable {
    int x;
}

public class FinalVariables {
    public static void main(String[] args) throws Exception {
        // A final variable is assigned exactly once.
        final int one = 1;
        if (one != 1) throw new AssertionError("final int");

        // A blank final: declared without initializer, assigned once later.
        final int blank;
        blank = 42;
        if (blank != 42) throw new AssertionError("blank final");

        // A final reference may still refer to a mutable object.
        final Mutable m = new Mutable();
        m.x = 1;                  // state may change
        m.x = 2;
        if (m.x != 2) throw new AssertionError("final reference's object state is mutable");
        // (The variable m always refers to the same object.)

        // A final array reference allows component mutation.
        final int[] a = new int[1];
        a[0] = 7;
        if (a[0] != 7) throw new AssertionError("final array components are mutable");

        // A constant variable is a final primitive or String with a constant
        // expression initializer.
        final String constant = "abc";
        if (!constant.equals("abc")) throw new AssertionError("constant variable");

        // Effectively final: not declared final, never assigned after init.
        int effectivelyFinal = 10;
        Runnable r = () -> {
            if (effectivelyFinal != 10) throw new AssertionError("effectively final");
        };
        r.run();

        // Implicitly final: interface field, try-with-resources resource,
        // multi-catch exception parameter. The interface field is implicitly
        // public static final; assignments to the other two are compile-time
        // errors checked by InterfaceFieldAssignment, TryResourceReassignment,
        // and MultiCatchReassignment.
        if (!Iface.CONST.equals("const")) throw new AssertionError("implicit final interface field");
        int constMods = Iface.class.getField("CONST").getModifiers();
        if (!java.lang.reflect.Modifier.isFinal(constMods)
                || !java.lang.reflect.Modifier.isStatic(constMods)
                || !java.lang.reflect.Modifier.isPublic(constMods)) {
            throw new AssertionError("interface field must be implicitly public static final");
        }

        // A uni-catch exception parameter is not implicitly final and may be
        // assigned to.
        try {
            throw new RuntimeException("first");
        } catch (RuntimeException e) {
            e = new RuntimeException("second");
            if (!"second".equals(e.getMessage())) {
                throw new AssertionError("uni-catch parameter is assignable");
            }
        }

        System.out.println("PASS");
    }

    interface Iface {
        // Interface fields are implicitly public static final.
        String CONST = "const";
    }
}
