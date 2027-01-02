/*
 * @test
 * @summary JVMS 6.5: pop2 form 1, dup_x2 form 2, dup2_x1 form 2 and dup2_x2
 *          forms 2/3/4 produce the documented stack ordering (checked with a
 *          position-weighted encoding); pop on long, swap on [long,int],
 *          dup2_x1 on [long,int], dup_x2 on [int,long] and dup2_x2 on the
 *          five-slot [long,int,long] shape match no documented form and are
 *          rejected with VerifyError.
 * @compile StackCat2Ops.jasm
 * @run main StackCat2OpsTest
 */

public class StackCat2OpsTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final String[] BAD_CLASSES = {
        "PopOnLong", "SwapOnLongInt", "Dup2X1OnLongInt",
        "DupX2OnIntLong", "Dup2X2OnLongIntLong"
    };

    public static void main(String[] args) throws Exception {
        check(StackCat2Ops.pop2Form1() == 9, "pop2 form 1 discards two category-1 values");
        check(StackCat2Ops.dupX2Form2() == 717, "dup_x2 form 2 [long,int] -> [int,long,int]");
        check(StackCat2Ops.dup2X1Form2() == 171, "dup2_x1 form 2 [int,long] -> [long,int,long]");
        check(StackCat2Ops.dup2X2Form2() == 1231, "dup2_x2 form 2 [int,int,long] -> [long,int,int,long]");
        check(StackCat2Ops.dup2X2Form3() == 25125, "dup2_x2 form 3 [long,int,int] -> [int,int,long,int,int]");
        check(StackCat2Ops.dup2X2Form4() == 313, "dup2_x2 form 4 [double,double] -> [double,double,double]");

        for (String name : BAD_CLASSES) {
            try {
                Class.forName(name);
                throw new AssertionError(name + ": no VerifyError thrown");
            } catch (VerifyError e) {
                check(true, name + ": VerifyError");
            }
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
