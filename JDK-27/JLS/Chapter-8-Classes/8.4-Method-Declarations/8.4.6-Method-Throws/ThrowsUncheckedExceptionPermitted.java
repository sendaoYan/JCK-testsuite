/*
 * @test
 * @summary JLS 8.4.6: it is permitted but not required to mention unchecked
 *          exception classes in a throws clause.
 * @run main ThrowsUncheckedExceptionPermitted
 */
import java.lang.reflect.Method;

public class ThrowsUncheckedExceptionPermitted {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }
    void m() throws RuntimeException { }
    public static void main(String[] args) throws Exception {
        new ThrowsUncheckedExceptionPermitted().m();
        Method m = ThrowsUncheckedExceptionPermitted.class.getDeclaredMethod("m");
        Class<?>[] declared = m.getExceptionTypes();
        check(declared.length == 1 && declared[0] == RuntimeException.class,
              "unchecked exception permitted in throws clause");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
