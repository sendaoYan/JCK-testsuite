/*
 * @test
 * @summary JLS 18.5.4 (Java SE 8): when one applicable method is more specific
 *          than another and the second method is generic, inference determines
 *          whether some instantiation of the generic method's type parameters
 *          makes the first method more specific.
 * @run main GenericMostSpecificTest
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;

public class GenericMostSpecificTest {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static String h(String s) { return "String"; }
    static <T> String h(T t) { return "T"; }

    static <T> String g(List<T> l) { return "List<T>"; }
    static <T> String g(Collection<T> c) { return "Collection<T>"; }

    static <T> String k(T a, List<T> b) { return "T,List<T>"; }
    static <T> String k(T a, Collection<T> b) { return "T,Collection<T>"; }

    public static void main(String[] args) {
        check("String".equals(h("a")),
              "h(String) is more specific than generic <T> h(T)");
        check("T".equals(h(1)),
              "generic <T> h(T) is the only applicable overload for Integer");

        check("List<T>".equals(g(new ArrayList<String>())),
              "List<T> is more specific than Collection<T>");
        check("Collection<T>".equals(g(new HashSet<String>())),
              "Collection<T> selected for a Set argument");

        check("T,List<T>".equals(k("a", Arrays.asList("b"))),
              "T,List<T> more specific than T,Collection<T> for a List argument");
        check("T,Collection<T>".equals(k("a", new HashSet<String>())),
              "T,Collection<T> selected for a Set argument");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
