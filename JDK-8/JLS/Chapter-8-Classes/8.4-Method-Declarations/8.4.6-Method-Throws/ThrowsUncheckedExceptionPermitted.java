/*
 * @test
 * @summary JLS 8.4.6 (Java SE 8): it is permitted but not required to mention unchecked
 *          exception classes in a throws clause.
 * @run main ThrowsUncheckedExceptionPermitted
 */
public class ThrowsUncheckedExceptionPermitted {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }
    void m() throws RuntimeException { }
    public static void main(String[] args) throws Exception {
        new ThrowsUncheckedExceptionPermitted().m();
        Class<?>[] thrown = ThrowsUncheckedExceptionPermitted.class
                .getDeclaredMethod("m").getExceptionTypes();
        check(thrown.length == 1 && thrown[0] == RuntimeException.class,
              "unchecked exception permitted in throws clause");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
