/*
 * @test
 * @summary JLS 8.4.8.3 (Java SE 8): an overriding method may not throw more checked
 *          exceptions than the overridden method, but may throw fewer.
 * @run main OverrideDoesNotThrowMoreChecked
 */
import java.io.IOException;
class Base { void m() throws IOException { } }
public class OverrideDoesNotThrowMoreChecked extends Base {
    @Override void m() { }
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }
    public static void main(String[] args) throws Exception {
        new OverrideDoesNotThrowMoreChecked().m();
        Class<?>[] sub = OverrideDoesNotThrowMoreChecked.class
                .getDeclaredMethod("m").getExceptionTypes();
        Class<?>[] base = Base.class.getDeclaredMethod("m").getExceptionTypes();
        check(base.length == 1 && base[0] == IOException.class,
              "overridden method declares IOException");
        check(sub.length == 0,
              "override may throw fewer checked exceptions");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
