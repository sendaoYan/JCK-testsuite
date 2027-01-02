/*
 * @test
 * @summary JLS 16.9 (Java SE 8): a blank final instance field is definitely
 *          assigned after an alternate constructor invocation this(...), so a
 *          constructor may read the field after delegating to another
 *          constructor that assigns it.
 * @run main ThisDelegationBlankFinalDA
 */

public class ThisDelegationBlankFinalDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    final int f;
    int read;

    ThisDelegationBlankFinalDA() {
        this(1);
        int x = f;
        read = x;
    }

    ThisDelegationBlankFinalDA(int v) {
        f = v;
    }

    public static void main(String[] args) {
        ThisDelegationBlankFinalDA t = new ThisDelegationBlankFinalDA();
        check(t.f == 1 && t.read == 1, "blank final assigned by delegated constructor is assigned after this(...)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
