/*
 * @test
 * @summary JLS 7.5.4: two or more static-import-on-demand declarations in the
 *          same compilation unit may name the same member; the effect is as
 *          if the member was imported exactly once.
 * @compile p/Base.java p/Sub.java StaticImportOnDemandSameMemberOnce.java
 * @run main StaticImportOnDemandSameMemberOnce
 */

import static p.Base.*;
import static p.Sub.*;

public class StaticImportOnDemandSameMemberOnce {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        check(inherited == 5, "same inherited member imported once");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
