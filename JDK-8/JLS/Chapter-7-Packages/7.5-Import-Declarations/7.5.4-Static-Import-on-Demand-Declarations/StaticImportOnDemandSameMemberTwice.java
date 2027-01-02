/*
 * @test
 * @summary JLS 7.5.4 (Java SE 8): two or more static-import-on-demand
 *          declarations may name the same member; the effect is as if the
 *          member was imported exactly once. Sub inherits Base.inherited, so
 *          importing both p.Base.* and p.Sub.* names the same member twice.
 * @compile p/Base.java p/Sub.java StaticImportOnDemandSameMemberTwice.java
 * @run main StaticImportOnDemandSameMemberTwice
 */

import static p.Base.*;
import static p.Sub.*;

public class StaticImportOnDemandSameMemberTwice {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        int v = inherited;
        check(v == 5, "inherited static field imported once via two on-demand imports");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
