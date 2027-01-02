/*
 * @test
 * @summary JLS 10.7: the members of an array type are the public final field
 *          length, the public method clone (overriding Object.clone and
 *          throwing no checked exceptions), and all members inherited from
 *          class Object except clone. Note: JDK reflection does not model
 *          array fields/methods (int[].class.getField("length") and
 *          getMethod("clone") throw NoSuchFieldException/NoSuchMethodException),
 *          so length's finality and clone's public access are exercised by
 *          source-level compilation (see ArrayLengthFinal and
 *          ObjectCloneNotInheritedByArray) and behavior.
 * @run main ArrayMembersAccessible
 */

import java.lang.reflect.Method;

public class ArrayMembersAccessible {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    static int[] cloneIntArray(int[] a) {
        return a.clone();   // public, returns int[], throws no checked exception
    }

    public static void main(String[] args) throws Exception {
        int[] a = { 1, 2, 3 };
        check(a.length == 3, "length field is accessible");
        check(a.length > 0, "length may be positive");
        check(new int[0].length == 0, "length may be zero");

        int[] b = cloneIntArray(a);
        check(b != a && b.length == 3 && b[2] == 3, "clone returns a new int[]");
        check(a.clone() instanceof int[], "clone of int[] returns int[]");
        check(new String[] { "x" }.clone() instanceof String[], "clone of String[] returns String[]");

        // All Object members are inherited and callable on an array.
        Class<?> c = a.getClass();
        check(c.getMethod("hashCode").getDeclaringClass() == Object.class, "hashCode from Object");
        check(c.getMethod("toString").getDeclaringClass() == Object.class, "toString from Object");
        check(c.getMethod("equals", Object.class).getDeclaringClass() == Object.class,
              "equals from Object");
        check(c.getMethod("getClass").getDeclaringClass() == Object.class, "getClass from Object");
        check(c.getMethod("notify").getDeclaringClass() == Object.class, "notify from Object");
        check(c.getMethod("wait").getDeclaringClass() == Object.class, "wait from Object");

        Object o = a;
        check(o.hashCode() == a.hashCode(), "Object.hashCode callable on array");
        check(o.toString().startsWith("["), "Object.toString callable on array");
        check(o.equals(a) && !o.equals(b), "Object.equals callable on array");

        // clone is the only Object method not inherited: Object.clone is
        // protected, while array's clone is public (checked at compile time
        // in ObjectCloneNotInheritedByArray).
        Method objClone;
        try {
            objClone = Object.class.getDeclaredMethod("clone");
        } catch (NoSuchMethodException e) {
            throw new AssertionError(e);
        }
        check(java.lang.reflect.Modifier.isProtected(objClone.getModifiers()),
              "Object.clone is protected");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
