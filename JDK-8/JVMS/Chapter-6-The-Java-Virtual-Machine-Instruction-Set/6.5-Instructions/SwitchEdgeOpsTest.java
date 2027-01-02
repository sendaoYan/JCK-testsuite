/*
 * @test
 * @summary JVMS 6.5: tableswitch matches low..high inclusive and defaults
 *          outside (including low=-1/high=1 with Integer.MIN_VALUE/MAX_VALUE
 *          keys going to default); a single-entry table low==high works; lookupswitch
 *          handles npairs=0 and Integer.MIN_VALUE/MAX_VALUE keys; leading
 *          nops exercise 0..3 bytes of alignment padding for both switch
 *          instructions; unsorted lookupswitch keys and tableswitch low>high
 *          are rejected with VerifyError.
 * @compile SwitchEdgeOps.jasm
 * @run main SwitchEdgeOpsTest
 */

public class SwitchEdgeOpsTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        check(SwitchEdgeOps.table0to2(0) == 10, "tableswitch low boundary");
        check(SwitchEdgeOps.table0to2(1) == 11, "tableswitch middle key");
        check(SwitchEdgeOps.table0to2(2) == 12, "tableswitch high boundary");
        check(SwitchEdgeOps.table0to2(-1) == -1, "tableswitch below low -> default");
        check(SwitchEdgeOps.table0to2(3) == -1, "tableswitch above high -> default");

        check(SwitchEdgeOps.tableMinus1to1(-1) == 10, "tableswitch low=-1 boundary");
        check(SwitchEdgeOps.tableMinus1to1(0) == 0, "tableswitch key 0");
        check(SwitchEdgeOps.tableMinus1to1(1) == 20, "tableswitch high=1 boundary");
        check(SwitchEdgeOps.tableMinus1to1(-2) == 99, "tableswitch below low=-1 -> default");
        check(SwitchEdgeOps.tableMinus1to1(2) == 99, "tableswitch above high=1 -> default");
        check(SwitchEdgeOps.tableMinus1to1(Integer.MIN_VALUE) == 99, "tableswitch MIN_VALUE -> default");
        check(SwitchEdgeOps.tableMinus1to1(Integer.MAX_VALUE) == 99, "tableswitch MAX_VALUE -> default");

        check(SwitchEdgeOps.tableSingle(5) == 55, "tableswitch low==high hit");
        check(SwitchEdgeOps.tableSingle(4) == -1, "tableswitch low==high default below");
        check(SwitchEdgeOps.tableSingle(6) == -1, "tableswitch low==high default above");
        check(SwitchEdgeOps.tableSingle(Integer.MIN_VALUE) == -1, "tableswitch key MIN -> default");
        check(SwitchEdgeOps.tableSingle(Integer.MAX_VALUE) == -1, "tableswitch key MAX -> default");

        check(SwitchEdgeOps.lookupBoundary(Integer.MIN_VALUE) == 1, "lookupswitch MIN_VALUE key");
        check(SwitchEdgeOps.lookupBoundary(Integer.MIN_VALUE + 1) == 0, "lookupswitch MIN_VALUE+1 default");
        check(SwitchEdgeOps.lookupBoundary(-2) == 2, "lookupswitch -2 key");
        check(SwitchEdgeOps.lookupBoundary(-1) == 0, "lookupswitch -1 default");
        check(SwitchEdgeOps.lookupBoundary(0) == 3, "lookupswitch 0 key");
        check(SwitchEdgeOps.lookupBoundary(1) == 4, "lookupswitch 1 key");
        check(SwitchEdgeOps.lookupBoundary(2) == 0, "lookupswitch 2 default");
        check(SwitchEdgeOps.lookupBoundary(Integer.MAX_VALUE - 1) == 5, "lookupswitch MAX-1 key");
        check(SwitchEdgeOps.lookupBoundary(Integer.MAX_VALUE) == 6, "lookupswitch MAX_VALUE key");

        check(SwitchEdgeOps.lookupZero(0) == 9, "lookupswitch npairs=0 always default");
        check(SwitchEdgeOps.lookupZero(Integer.MIN_VALUE) == 9, "lookupswitch npairs=0 default for any key");

        check(SwitchEdgeOps.tablePad1(2) == 12 && SwitchEdgeOps.tablePad1(1) == 11
              && SwitchEdgeOps.tablePad1(9) == -1, "tableswitch with 1 leading nop");
        check(SwitchEdgeOps.tablePad2(0) == 10 && SwitchEdgeOps.tablePad2(2) == 12
              && SwitchEdgeOps.tablePad2(-1) == -1, "tableswitch with 2 leading nops");
        check(SwitchEdgeOps.tablePad3(0) == 10 && SwitchEdgeOps.tablePad3(1) == 11
              && SwitchEdgeOps.tablePad3(3) == -1, "tableswitch with 3 leading nops");

        check(SwitchEdgeOps.lookupPad1(3) == 33 && SwitchEdgeOps.lookupPad1(4) == 44
              && SwitchEdgeOps.lookupPad1(5) == -1, "lookupswitch with 1 leading nop");
        check(SwitchEdgeOps.lookupPad2(3) == 33 && SwitchEdgeOps.lookupPad2(4) == 44
              && SwitchEdgeOps.lookupPad2(0) == -1, "lookupswitch with 2 leading nops");
        check(SwitchEdgeOps.lookupPad3(3) == 33 && SwitchEdgeOps.lookupPad3(4) == 44
              && SwitchEdgeOps.lookupPad3(-1) == -1, "lookupswitch with 3 leading nops");

        try {
            Class.forName("LookupUnsortedBad");
            throw new AssertionError("LookupUnsortedBad: no VerifyError thrown");
        } catch (VerifyError e) {
            check(true, "LookupUnsortedBad: VerifyError");
        }
        try {
            Class.forName("TableswitchLowGtHighBad");
            throw new AssertionError("TableswitchLowGtHighBad: no VerifyError thrown");
        } catch (VerifyError e) {
            check(true, "TableswitchLowGtHighBad: VerifyError");
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
