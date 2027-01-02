/*
 * @test
 * @summary JLS 8.4.3.1 (Example 8.4.3.1-1) (Java SE 8): an abstract class can
 *          override an abstract method by providing another abstract method
 *          declaration that refines the return type or declares a more limited
 *          set of checked exceptions.
 * @run main AbstractMethodRefinesThrows
 */
class BufferEmpty extends Exception { }
class BufferError extends Exception { }
interface Buffer {
    char get() throws BufferEmpty, BufferError;
}
abstract class InfiniteBuffer implements Buffer {
    public abstract char get() throws BufferError;
}
class ConcreteBuffer extends InfiniteBuffer {
    public char get() { return 'x'; }
}
public class AbstractMethodRefinesThrows {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }
    public static void main(String[] args) throws Exception {
        Buffer b = new ConcreteBuffer();
        check(b.get() == 'x', "concrete subclass implements refined abstract method");
        java.lang.reflect.Method m = InfiniteBuffer.class.getDeclaredMethod("get");
        Class<?>[] ex = m.getExceptionTypes();
        check(ex.length == 1 && ex[0] == BufferError.class,
              "InfiniteBuffer.get declares only BufferError");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
