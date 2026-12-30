/*
 * @test
 * @summary JLS 14.4.1 / 18.5.2: a local variable declared with var infers its type
 *          from a diamond class instance creation initializer. With no target
 *          type, a diamond infers ArrayList<Object> (not ArrayList<String>).
 * @run main VarDiamond
 */

import java.util.ArrayList;
import java.util.List;

public class VarDiamond {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Overload probe: distinguishes the static type of the var. A diamond with
    // no target type infers ArrayList<Object>, so only the ArrayList<Object>
    // overload is applicable (ArrayList<String> is not convertible to it).
    static String probe(ArrayList<Object> l) { return "ArrayList<Object>"; }
    static String probe(List<String> l)        { return "List<String>"; }

    public static void main(String[] args) {
        var list = new ArrayList<>();   // true diamond: no target type
        list.add("a");
        check("ArrayList<Object>".equals(probe(list)),
              "var + diamond infers ArrayList<Object>");

        var nested = new ArrayList<List<String>>();  // explicit inner type argument
        nested.add(List.of("a"));
        check(nested.get(0).size() == 1, "var with nested explicit type argument");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
