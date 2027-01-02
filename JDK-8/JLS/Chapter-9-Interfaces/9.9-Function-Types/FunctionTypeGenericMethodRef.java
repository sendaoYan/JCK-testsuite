/*
 * @test
 * @summary JLS 9.9 (Example 9.9-2): a generic function type for a functional
 *          interface may be implemented by a method reference expression.
 * @run main FunctionTypeGenericMethodRef
 */

interface GM1 { <E extends Exception> Object m() throws E; }
interface GM2 { <F extends Exception> String m() throws Exception; }
interface GM extends GM1, GM2 {}

class GenMethods {
    static <E extends Exception> String gen() throws E { return "x"; }
}

public class FunctionTypeGenericMethodRef {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        GM g = GenMethods::<RuntimeException>gen;
        Object r = g.m();
        check("x".equals(r), "generic function type implemented by method reference");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
