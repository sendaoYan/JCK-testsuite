/*
 * @test
 * @summary JLS 17.6 (Java SE 8): every field is distinct; updates to one
 *          field must not interact with reads or updates of any other field.
 *          Eight threads update eight adjacent byte fields of one object;
 *          each thread's sequential consistency check must not fail.
 * @run main FieldTearing
 */

public class FieldTearing {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Fields {
        byte b0, b1, b2, b3, b4, b5, b6, b7;
    }

    static final int LENGTH = 8;
    static final int ITERS = 200_000;
    static final Fields fields = new Fields();
    static final boolean[] failed = new boolean[LENGTH];

    static byte get(int i) {
        switch (i) {
            case 0: return fields.b0;
            case 1: return fields.b1;
            case 2: return fields.b2;
            case 3: return fields.b3;
            case 4: return fields.b4;
            case 5: return fields.b5;
            case 6: return fields.b6;
            default: return fields.b7;
        }
    }

    static void set(int i, byte v) {
        switch (i) {
            case 0: fields.b0 = v; break;
            case 1: fields.b1 = v; break;
            case 2: fields.b2 = v; break;
            case 3: fields.b3 = v; break;
            case 4: fields.b4 = v; break;
            case 5: fields.b5 = v; break;
            case 6: fields.b6 = v; break;
            default: fields.b7 = v;
        }
    }

    public static void main(String[] args) throws Exception {
        Thread[] threads = new Thread[LENGTH];
        for (int id = 0; id < LENGTH; id++) {
            final int i = id;
            threads[id] = new Thread(() -> {
                byte v = 0;
                for (int n = 0; n < ITERS; n++) {
                    byte v2 = get(i);
                    if (v != v2) {
                        failed[i] = true;
                        return;
                    }
                    v++;
                    set(i, v);
                }
            });
            threads[id].start();
        }
        for (Thread t : threads) t.join();
        for (int i = 0; i < LENGTH; i++) {
            check(!failed[i], "no word tearing on adjacent byte field " + i);
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
