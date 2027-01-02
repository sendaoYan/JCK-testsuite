/*
 * @test
 * @summary JLS 4.5.1 (Java SE 8): containment rules for wildcard type
 *          arguments: ? extends T <= ? extends S if T <: S; ? extends T <= ?;
 *          ? super T <= ? super S if S <: T; ? super T <= ?; ? super T <=
 *          ? extends Object; T <= ? extends T; T <= ? super T; and
 *          ? extends Object is equivalent to ?.
 * @run main WildcardContainment
 */

import java.util.ArrayList;
import java.util.List;

public class WildcardContainment {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        // ? super Number <= ? super Integer because Integer <: Number.
        List<? super Number> lsn = new ArrayList<Object>();
        List<? super Integer> lsi = lsn;

        List<Integer> li = new ArrayList<Integer>();
        li.add(Integer.valueOf(7));

        // T <= ? extends T; ? extends Integer <= ? extends Number.
        List<? extends Number> len = li;
        List<? extends Integer> lei = li;
        List<? extends Number> len2 = lei;

        // T <= ? super T.
        List<? super Integer> lsi2 = li;

        // ? extends T <= ?; ? super T <= ?.
        List<?> lu = lei;
        List<?> lu2 = lsn;

        // ? super T <= ? extends Object.
        List<? extends Object> leo = lsi2;

        // ? extends Object is equivalent to the unbounded wildcard ?.
        List<? extends Object> leo2 = lu;
        List<?> lu3 = leo;

        check(len.size() == 1 && len.get(0).equals(Integer.valueOf(7)), "len");
        check(len2.size() == 1 && len2.get(0).equals(Integer.valueOf(7)), "len2");
        check(lei.size() == 1 && lei.get(0).equals(Integer.valueOf(7)), "lei");
        check(lu.size() == 1 && lu2.isEmpty(), "unbounded wildcard");
        check(leo.size() == 1, "? super T <= ? extends Object");
        check(leo2.size() == 1 && lu3.size() == 1, "? extends Object equivalent to ?");

        lsi.add(Integer.valueOf(3));
        lsn.add(Integer.valueOf(4));
        lsi2.add(Integer.valueOf(5));
        check(lsn.size() == 2 && lsi.size() == 2 && lsi2.size() == 2, "wildcard adds");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
