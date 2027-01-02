/*
 * @test
 * @summary JLS 4.10.2 (Java SE 8): the direct supertypes of a parameterized
 *          type C<T1,...,Tn> include C<S1,...,Sn> where Si contains Ti
 *          (JLS 4.5.1); List<? extends Number> is a supertype of
 *          List<Integer>.
 * @run main ParameterizedContainmentSupertype
 */

import java.util.ArrayList;
import java.util.List;

public class ParameterizedContainmentSupertype {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        ArrayList<Integer> ai = new ArrayList<Integer>();
        ai.add(Integer.valueOf(3));
        List<? extends Number> len = ai;
        check(len.size() == 1 && len.get(0).equals(Integer.valueOf(3)),
                "List<Integer> <: List<? extends Number>");

        ArrayList<String> as = new ArrayList<String>();
        as.add("s");
        List<?> lu = as;
        check(lu.size() == 1 && "s".equals(lu.get(0)), "List<String> <: List<?>");

        List<? super Integer> lsi = new ArrayList<Number>();
        lsi.add(Integer.valueOf(4));
        check(lsi.size() == 1, "List<Number> <: List<? super Integer>");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
