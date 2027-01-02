/*
 * @test
 * @summary JLS 15.25.3 (Java SE 8): a reference conditional expression in an
 *          assignment context is poly and passes its target type down to its
 *          operands, so lambdas may be operands; a standalone reference
 *          conditional expression has type lub of the boxed operand types, so
 *          primitive operands are boxed and the common supertype's members are
 *          available.
 * @run main ConditionalStandaloneLubAndPolyLambda
 */

import java.util.function.Function;

public class ConditionalStandaloneLubAndPolyLambda {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static boolean cond(boolean v) { return v; }

    public static void main(String[] args) {
        // Poly reference conditional: both lambdas receive the target type
        // Function<Integer, Integer> from the assignment context.
        Function<Integer, Integer> f = cond(true) ? (x -> x) : (x -> -x);
        Function<Integer, Integer> g = cond(false) ? (x -> x) : (x -> -x);
        check(f.apply(3) == 3, "poly true branch lambda x -> x");
        check(g.apply(3) == -3, "poly false branch lambda x -> -x");

        // Standalone reference conditional with primitive int and String:
        // int is boxed to Integer, and the lub of Integer and String has
        // Object's methods.  The selected int value is observed as Integer.
        Object kind = (cond(true) ? 1 : "s").getClass();
        check(kind == Integer.class, "int operand boxed in standalone reference conditional");
        Object kind2 = (cond(false) ? 1 : "s").getClass();
        check(kind2 == String.class, "String operand chosen in standalone reference conditional");

        // The lub of String and StringBuilder has CharSequence's length().
        check((cond(true) ? "s" : new StringBuilder("t")).length() == 1,
              "lub of String and StringBuilder exposes CharSequence.length()");
        check((cond(false) ? "s" : new StringBuilder("t")).length() == 1,
              "lub member call on the StringBuilder branch");

        // Two class types: lub(Dog, Cat) is Animal.
        Dog dog = new Dog();
        Cat cat = new Cat();
        check((cond(true) ? dog : cat).sound().equals("woof"),
              "standalone reference conditional of Dog and Cat has type Animal");

        System.out.println("PASS (" + passed + " assertions)");
    }

    static class Animal { String sound() { return "animal"; } }
    static class Dog extends Animal { String sound() { return "woof"; } }
    static class Cat extends Animal { String sound() { return "meow"; } }
}
