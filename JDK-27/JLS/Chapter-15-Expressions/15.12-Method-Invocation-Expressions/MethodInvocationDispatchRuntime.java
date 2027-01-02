/*
 * @test
 * @summary JLS 15.12.4.4: if the target reference of an instance method
 *          invocation is null, NullPointerException is thrown; a cast of this
 *          does not change the dynamically dispatched method (Example
 *          15.12.4.4-2), whereas super.s() invokes the superclass method;
 *          a private method is invoked directly.
 * @run main MethodInvocationDispatchRuntime
 */

public class MethodInvocationDispatchRuntime {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class T1 { String s() { return "1"; } }
    static class T2 extends T1 { String s() { return "2"; } }
    static class T3 extends T2 {
        String s() { return "3"; }
        String[] all() {
            return new String[] { s(), super.s(), ((T2) this).s(), ((T1) this).s() };
        }
    }

    private int priv() { return 7; }

    public static void main(String[] args) {
        boolean npe = false;
        try {
            ((String) null).length();
        } catch (NullPointerException e) {
            npe = true;
        }
        check(npe, "null target reference throws NullPointerException");

        String[] r = new T3().all();
        check(r[0].equals("3") && r[1].equals("2")
                && r[2].equals("3") && r[3].equals("3"),
                "Example 15.12.4.4-2: 3 / 2 / 3 / 3");

        check(new MethodInvocationDispatchRuntime().priv() == 7,
                "private method invoked directly");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
