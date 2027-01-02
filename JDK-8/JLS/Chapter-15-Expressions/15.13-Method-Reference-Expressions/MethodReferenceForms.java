/*
 * @test
 * @summary JLS 15.13 (Java SE 8): valid method reference forms - static
 *          method, unbound instance method, instance method bound to a Primary
 *          or ExpressionName, constructor reference with inferred or explicit
 *          type arguments, and array constructor reference; explicit type
 *          arguments appear to the right of ::.
 * @run main MethodReferenceForms
 */

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Supplier;

public class MethodReferenceForms {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Box {
        final String value;
        Box() { value = "empty"; }
        Box(String v) { value = v; }
        String get() { return value; }
    }

    public static void main(String[] args) {
        Function<String, Integer> len = String::length;     // unbound instance method
        check(len.apply("abcd") == 4, "String::length");

        Function<String, String> valueOf = String::valueOf; // static method, overload resolved by target
        check("x".equals(valueOf.apply("x")), "String::valueOf");

        Supplier<String> empty = String::new;               // constructor, inferred
        check(empty.get().isEmpty(), "String::new");

        Function<String, Box> mk = Box::new;
        check("v".equals(mk.apply("v").get()), "Box::new with argument");

        Supplier<List<String>> sl = Collections::<String>emptyList;   // explicit type argument after ::
        check(sl.get().isEmpty(), "Collections::<String>emptyList");

        IntFunction<int[]> arr = int[]::new;                // array constructor
        check(arr.apply(4).length == 4, "int[]::new");

        IntFunction<String[]> sarr = String[]::new;
        check(sarr.apply(2).length == 2, "String[]::new");

        List<String> list = new ArrayList<>();
        list.add("e");
        Supplier<Integer> size = list::size;                // bound to ExpressionName
        check(size.get() == 1, "list::size");

        String s = "abc";
        Supplier<Integer> slen = s::length;                 // bound to Primary
        check(slen.get() == 3, "s::length");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
