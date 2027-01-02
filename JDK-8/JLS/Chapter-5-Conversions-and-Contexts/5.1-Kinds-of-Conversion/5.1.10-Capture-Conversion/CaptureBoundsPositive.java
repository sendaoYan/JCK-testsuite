/*
 * @test
 * @summary JLS 5.1.10 (Java SE 8): capture conversion bounds. For ? super B
 *          the fresh type variable has lower bound B (so writes of B are
 *          allowed and reads have type Object). For ? extends B the fresh
 *          type variable has upper bound glb(B, U), so it can be read as B and
 *          satisfies a method type variable bounded by B.
 * @run main CaptureBoundsPositive
 */

import java.util.ArrayList;
import java.util.List;

interface A {}
interface B {}
class AB implements A, B {}

public class CaptureBoundsPositive {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // When T is inferred as AB, the captured wildcard's upper bound is
    // glb(AB, B); it is assignable to B.
    static <T extends B> T firstB(List<? extends T> l) { return l.get(0); }
    static <T extends A> T firstA(List<? extends T> l) { return l.get(0); }

    public static void main(String[] args) {
        // ? super Integer: lower bound Integer, upper bound Object.
        List<? super Integer> lsi = new ArrayList<Number>();
        lsi.add(1);
        lsi.add(Integer.valueOf(2));
        Object o = lsi.get(0);
        check(o.equals(1), "List<? super Integer>.get returns Object");
        check(lsi.size() == 2, "write through ? super Integer");

        // ? extends Number: upper bound Number.
        List<Integer> li = new ArrayList<Integer>();
        li.add(42);
        List<? extends Number> ln = li;
        Number n = ln.get(0);
        check(n.intValue() == 42, "read through ? extends Number");

        // glb(B, upper bound of T) for T = AB.
        List<AB> lab = new ArrayList<AB>();
        AB ab = new AB();
        lab.add(ab);
        List<? extends AB> labe = lab;
        B b = firstB(labe);
        check(b == ab, "? extends AB satisfies T extends B");
        A a = firstA(labe);
        check(a == ab, "? extends AB satisfies T extends A");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
