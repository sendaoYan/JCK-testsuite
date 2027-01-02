/*
 * @test
 * @summary JLS 8.4.8.3: an overriding method may not throw more checked
 *          exceptions than the overridden method, but may throw fewer.
 * @run main OverrideDoesNotThrowMoreChecked
 */
import java.io.IOException;
import java.lang.reflect.Method;

class Base { void m() throws IOException { } }
public class OverrideDoesNotThrowMoreChecked extends Base {
    @Override void m() { }
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }
    public static void main(String[] args) throws Exception {
        new OverrideDoesNotThrowMoreChecked().m();
        Method overriding = OverrideDoesNotThrowMoreChecked.class.getDeclaredMethod("m");
        Method overridden = Base.class.getDeclaredMethod("m");
        check(overriding.getExceptionTypes().length == 0,
              "override may throw fewer checked exceptions");
        Class<?>[] baseThrows = overridden.getExceptionTypes();
        check(baseThrows.length == 1 && baseThrows[0] == IOException.class,
              "overridden method throws IOException");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
