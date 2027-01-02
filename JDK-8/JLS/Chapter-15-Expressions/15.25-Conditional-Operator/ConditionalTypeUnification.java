/*
 * @test
 * @summary JLS 15.25 (Java SE 8): the type of a conditional expression is
 *          determined by the second and third operands. Numeric conditional
 *          expressions follow the type tables of JLS 15.25 (e.g. byte/short ->
 *          short; char with a constant int representable as char -> char); a
 *          primitive and its boxed counterpart unbox to the primitive; a
 *          reference conditional expression in an assignment context is a poly
 *          expression whose type is the target type (JLS 15.25.3).
 * @run main ConditionalTypeUnification
 */

public class ConditionalTypeUnification {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static boolean cond(boolean v) { return v; }

    static class Animal { String sound() { return "animal"; } }
    static class Dog extends Animal { String sound() { return "woof"; } }
    static class Cat extends Animal { String sound() { return "meow"; } }

    public static void main(String[] args) {
        check((cond(true) ? 1 : 2) == 1, "int/int -> int");
        short bs = cond(true) ? (byte) 1 : (short) 2;
        check(bs == 1, "byte/short -> short (JLS 15.25-A: type is short, not int)");
        // JLS 15.25-A: char and a constant int representable as char -> char.
        // Assigning to char without a cast only compiles if the expression type
        // is char, not int.
        char ci = cond(true) ? 'a' : 2;
        check(ci == 97, "char/int -> char (JLS 15.25-A: type is char, not int)");
        check((cond(true) ? 1 : 2L) == 1L, "int/long -> long");
        check((cond(true) ? 1 : 2.0) == 1.0, "int/double -> double");
        check((cond(true) ? 1.0f : 2.0) == 1.0, "float/double -> double");

        Object r = cond(true) ? "a" : "b";
        check(r.equals("a"), "String/String in Object target context (poly)");

        // JLS 15.25.2 / Table 15.25-A: Integer and Double are both numeric
        // operands, so this is a numeric conditional expression of type double
        // (binary numeric promotion), not a reference poly expression. The
        // result is boxed to Double when assigned to Number.
        Number n = cond(true) ? Integer.valueOf(1) : Double.valueOf(2.0);
        check(n instanceof Double,
              "Integer/Double numeric conditional has type double (boxed to Double)");
        check(n.doubleValue() == 1.0, "Integer/Double numeric conditional value");

        // JLS 15.25.3: a standalone reference conditional expression has type
        // lub(Dog, Cat) = Animal; the member sound() is callable on that type.
        Dog dog = new Dog();
        Cat cat = new Cat();
        check((cond(true) ? dog : cat).sound().equals("woof"),
              "standalone reference conditional type is lub(Dog, Cat) = Animal");

        Integer boxed = cond(true) ? 1 : Integer.valueOf(2);
        check(boxed == 1, "int/Integer -> int (unboxing)");

        Object nil = cond(true) ? null : "x";
        check(nil == null, "null/String in Object target context (poly)");
        String sn = cond(true) ? null : null;
        check(sn == null, "null/null in String target context (poly)");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
