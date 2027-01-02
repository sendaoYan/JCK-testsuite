/*
 * @test
 * @summary JLS 17.6: every field is considered distinct; two threads updating
 *          adjacent byte fields must not interfere with each other's reads or
 *          updates (no word tearing), symmetric to the byte-array case.
 * @run main WordTearingFields
 */

public class WordTearingFields {
    static byte b1;
    static byte b2;
    static final int ITERS = 200_000;

    public static void main(String[] args) throws Exception {
        final boolean[] failed = new boolean[2];

        Thread t1 = new Thread(() -> {
            byte v = 0;
            for (int i = 0; i < ITERS; i++) {
                byte v2 = b1;
                if (v != v2) {
                    failed[0] = true;
                    return;
                }
                v++;
                b1 = v;
            }
        });
        Thread t2 = new Thread(() -> {
            byte v = 0;
            for (int i = 0; i < ITERS; i++) {
                byte v2 = b2;
                if (v != v2) {
                    failed[1] = true;
                    return;
                }
                v++;
                b2 = v;
            }
        });

        t1.start();
        t2.start();
        t1.join(10_000);
        t2.join(10_000);
        if (t1.isAlive() || t2.isAlive()) throw new AssertionError("writer thread did not finish");
        if (failed[0]) throw new AssertionError("word tearing between adjacent byte fields b1/b2 (b1)");
        if (failed[1]) throw new AssertionError("word tearing between adjacent byte fields b1/b2 (b2)");
        if (b1 != (byte) ITERS || b2 != (byte) ITERS)
            throw new AssertionError("final field values b1=" + b1 + " b2=" + b2
                    + ", expected " + (byte) ITERS);

        System.out.println("PASS");
    }
}
