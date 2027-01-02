/*
 * @test
 * @summary JLS 9.3.1 (Java SE 8): the initializer of an interface field need
 *          not be a constant expression; it is evaluated once at interface
 *          initialization and the resulting value is assigned to the final
 *          field.
 * @run main InterfaceFieldInitializerNotConstant
 */

public class InterfaceFieldInitializerNotConstant {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface I {
        Object o = new Object();
        int[] arr = {1, 2, 3};
    }

    public static void main(String[] args) {
        check(I.o != null, "non-constant initializer new Object() accepted");
        Object first = I.o;
        Object second = I.o;
        check(first == second, "same object observed on repeated reads");
        check(I.arr.length == 3 && I.arr[2] == 3, "array initializer accepted");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
