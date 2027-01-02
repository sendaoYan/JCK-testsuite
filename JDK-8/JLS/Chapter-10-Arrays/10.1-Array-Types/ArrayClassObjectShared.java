/*
 * @test
 * @summary JLS 10.1 / 10.8 (Java SE 8, Example 10.8-2): every array has an
 *          associated Class object, shared with all other arrays with the same
 *          component type.
 * @run main ArrayClassObjectShared
 */

public class ArrayClassObjectShared {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        int[] ia = new int[3];
        int[] ib = new int[6];
        check(ia != ib, "different array instances");
        check(ia.getClass() == ib.getClass(), "int[3] and int[6] share Class object");
        check(ia.getClass() == int[].class, "Class object is int[].class");

        check(new String[1].getClass() == new String[5].getClass(),
              "String arrays of different lengths share Class object");
        check(new String[1].getClass() == String[].class, "String[] Class object");
        check(new String[1].getClass() != new Object[1].getClass(),
              "different component types have different Class objects");
        check(new int[2][3].getClass() == new int[1][1].getClass(),
              "int[][] arrays share Class object");
        check(new int[2][3].getClass() == int[][].class, "Class object is int[][].class");
        check(!int[].class.equals(int[][].class), "int[] and int[][] are distinct types");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
