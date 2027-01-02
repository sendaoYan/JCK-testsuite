/*
 * @test
 * @summary JLS 15.25 (Java SE 27): the type of a conditional expression is
 *          determined by the second and third operands. Numeric conditional
 *          expressions follow the type tables of JLS 15.25 (e.g. byte/short ->
 *          short; char with a constant int representable as char -> char); a
 *          primitive and its boxed counterpart unbox to the primitive; a
 *          reference conditional expression in an assignment context is a poly
 *          expression whose type is the target type (JLS 15.25.3), passing the
 *          context down to lambda operands and generic method invocations.
 * @run main ConditionalTypeUnification
 */

public class ConditionalTypeUnification {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static boolean cond(boolean v) { return v; }

    interface IntFn { int apply(int x); }

    static IntFn chooseFn(boolean b, IntFn f1, IntFn f2) {
        return b ? (x -> x) : (x -> -x);
    }

    static Class<? super Integer> chooseClass(boolean b,
                                              Class<Integer> c1,
                                              Class<Number> c2) {
        return b ? c1 : c2;
    }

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

        // JLS 15.25.3: in an assignment context a reference conditional
        // expression is a poly expression whose type is the target type; each
        // operand is checked for compatibility with Number, not combined by lub.
        Number n = cond(true) ? Integer.valueOf(1) : Double.valueOf(2.0);
        check(n.intValue() == 1, "Integer/Double in Number target context (poly)");

        Integer boxed = cond(true) ? 1 : Integer.valueOf(2);
        check(boxed == 1, "int/Integer -> int (unboxing)");

        // JLS 15.25.1: both operands Boolean -> Boolean; otherwise boolean.
        Object bo = cond(true) ? Boolean.TRUE : Boolean.FALSE;
        check(bo instanceof Boolean, "Boolean/Boolean -> Boolean");
        var boVar = cond(true) ? Boolean.TRUE : Boolean.FALSE;
        check(boVar.getClass() == Boolean.class, "Boolean/Boolean expression type is Boolean");
        boolean bp = cond(true) ? true : Boolean.TRUE;
        check(bp, "boolean/Boolean -> boolean (unboxing)");
        Boolean condBox = Boolean.TRUE;
        check((condBox ? 1 : 2) == 1, "Boolean condition is unboxed");

        // JLS 15.25.2: byte/constant int representable in byte -> byte;
        // Byte/constant int -> unboxing type byte.
        byte bconst = cond(true) ? 1 : (byte) 0;
        check(bconst == 1, "int constant/byte -> byte");
        byte bbox = cond(true) ? Byte.valueOf((byte) 1) : 2;
        check(bbox == 1, "Byte/constant int -> byte (unboxing type)");

        // conditional operator is right-associative
        int a = 1, b = 10, c = 2, d = 20, e = 30;
        int right = a == 0 ? b : c == 2 ? d : e;
        check(right == 20, "a==0 ? b : c==2 ? d : e is right-associative");

        // JLS 15.25.3: a poly reference conditional passes context to lambda operands
        IntFn fn = chooseFn(false, x -> x, x -> -x);
        check(fn.apply(3) == -3, "conditional passes target type to lambda operands");
        IntFn fn2 = chooseFn(true, x -> x, x -> -x);
        check(fn2.apply(3) == 3, "conditional selects the then lambda");
        // and allows generic method invocations (the JLS choose example)
        check(chooseClass(true, Integer.class, Number.class) == Integer.class,
                "Class<? super Integer> choose(b, Class<Integer>, Class<Number>)");
        check(chooseClass(false, Integer.class, Number.class) == Number.class,
                "conditional returns the selected Class");

        Object nil = cond(true) ? null : "x";
        check(nil == null, "null/String in Object target context (poly)");
        String sn = cond(true) ? null : null;
        check(sn == null, "null/null in String target context (poly)");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
