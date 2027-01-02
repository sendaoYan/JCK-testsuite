/*
 * @test
 * @summary JLS 8.1.3 (Java SE 8): the immediately enclosing type declaration of
 *          an inner class may be an interface when the class is declared in a
 *          default method body; such a local class has an immediately enclosing
 *          instance of that interface type.
 * @run main DefaultMethodLocalClass
 */
interface Maker {
    int base();
    default Object make() {
        int captured = base();
        class Local {
            int f() { return base() + captured; }
            int viaInterfaceThis() { return Maker.this.base() + captured; }
        }
        return new Local();
    }
}
class MakerImpl implements Maker {
    public int base() { return 10; }
}
public class DefaultMethodLocalClass {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }
    public static void main(String[] args) throws Exception {
        Maker m = new MakerImpl();
        Object local = m.make();
        check(local.getClass().getEnclosingClass() == Maker.class,
              "local class declared in interface default method is enclosed by the interface");
        java.lang.reflect.Method f = local.getClass().getDeclaredMethod("f");
        f.setAccessible(true);
        check(((Integer) f.invoke(local)) == 20,
              "local class uses enclosing interface instance");
        java.lang.reflect.Method q = local.getClass().getDeclaredMethod("viaInterfaceThis");
        q.setAccessible(true);
        check(((Integer) q.invoke(local)) == 20,
              "Maker.this denotes the immediately enclosing interface instance");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
