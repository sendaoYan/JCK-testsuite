/*
 * @test
 * @summary JLS 6.6.1 Example 6.6-4 (Java SE 8): a package-access method of a
 *          public class is not accessible to or inherited by a subclass in
 *          another package, so PlusPoint.move does not override Point.move
 *          and Point.moveAlso never dispatches to PlusPoint.move.
 * @compile Point.java PlusPoint.java MoveAlsoDispatch.java
 * @run main mpnt.MoveAlsoDispatch
 */

package mpnt;

public class MoveAlsoDispatch {
    static int passed = 0;
    static void check(boolean c, String w) { if (c) passed++; else throw new AssertionError(w); }

    public static void main(String[] args) {
        PlusPoint pp = new PlusPoint();
        pp.moveAlso(1, 1);
        check(pp.moveCalls == 0, "Point.moveAlso does not dispatch to PlusPoint.move");
        check(pp.x == 1 && pp.y == 1, "Point.move updated x and y");
        pp.move(2, 2);
        check(pp.moveCalls == 1, "PlusPoint.move is an unrelated method");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
