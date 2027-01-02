/*
 * @test
 * @summary JLS 15.5 (Java SE 8): a compiler-inserted cast on a non-reifiable
 *          type may detect an inconsistency at run time and throw
 *          ClassCastException; here reading from a List<String> that was
 *          populated through a raw List with an Integer throws.
 * @run main NonReifiableInsertedCast
 */

import java.util.ArrayList;
import java.util.List;

public class NonReifiableInsertedCast {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void main(String[] args) {
        List raw = new ArrayList();
        raw.add(1);
        List<String> l = raw;   // unchecked conversion
        try {
            String s = l.get(0);
            check(false, "expected ClassCastException, got " + s);
        } catch (ClassCastException e) {
            passed++;
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
