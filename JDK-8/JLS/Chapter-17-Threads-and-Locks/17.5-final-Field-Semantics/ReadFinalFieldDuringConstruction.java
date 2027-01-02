/*
 * @test
 * @summary JLS 17.5.2 (Java SE 8): a read of a final field of an object
 *          within the constructing thread is ordered with respect to the
 *          initialization of that field by the constructor: before the
 *          assignment it sees the default value, after the assignment it
 *          sees the assigned value.
 * @run main ReadFinalFieldDuringConstruction
 */

public class ReadFinalFieldDuringConstruction {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int[] seen = new int[2];
    static int idx;

    final int x;

    ReadFinalFieldDuringConstruction() {
        print();
        x = 1;
        print();
    }

    void print() {
        seen[idx++] = this.x;
    }

    public static void main(String[] args) {
        new ReadFinalFieldDuringConstruction();
        check(seen[0] == 0, "read before assignment sees default 0, was " + seen[0]);
        check(seen[1] == 1, "read after assignment sees 1, was " + seen[1]);
        System.out.println("PASS (" + passed + " assertions)");
    }
}
