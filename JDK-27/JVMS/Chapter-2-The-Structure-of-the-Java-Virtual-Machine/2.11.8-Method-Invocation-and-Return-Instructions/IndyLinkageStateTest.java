/*
 * @test
 * @summary JVMS 2.11.8: each occurrence of an invokedynamic instruction has a
 *          unique linkage state.  Two distinct invokedynamic instructions
 *          referencing the same bootstrap method and the same name and type
 *          each run the bootstrap once and receive distinct CallSite objects;
 *          repeated execution of one instruction runs the bootstrap only once.
 * @compile IndyLinkageBootstrap.java
 * @compile IndyLinkageState.jasm
 * @run main IndyLinkageStateTest
 */

public class IndyLinkageStateTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        check("indy".equals(IndyLinkageState.callA()),
                "first execution of the first invokedynamic calls its target");
        check(IndyLinkageBootstrap.calls == 1,
                "bootstrap ran once for the first occurrence (calls="
                        + IndyLinkageBootstrap.calls + ")");
        check("indy".equals(IndyLinkageState.callA()),
                "second execution of the same invokedynamic calls the target");
        check(IndyLinkageBootstrap.calls == 1,
                "bootstrap is not re-run on subsequent executions (calls="
                        + IndyLinkageBootstrap.calls + ")");

        check("indy".equals(IndyLinkageState.callB()),
                "first execution of the second invokedynamic calls its target");
        check(IndyLinkageBootstrap.calls == 2,
                "bootstrap ran once for the second occurrence (calls="
                        + IndyLinkageBootstrap.calls + ")");
        check(IndyLinkageBootstrap.sites[0] != null && IndyLinkageBootstrap.sites[1] != null
                && IndyLinkageBootstrap.sites[0] != IndyLinkageBootstrap.sites[1],
                "the two invokedynamic occurrences have distinct CallSite objects");

        check("indy".equals(IndyLinkageState.callB()),
                "second execution of the second invokedynamic calls the target");
        check(IndyLinkageBootstrap.calls == 2,
                "the second occurrence's bootstrap also runs only once");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
