/*
 * @test
 * @summary JLS 17.5 / 17.5.1 (Example 17.5-1): a thread that sees a reference
 *          to an object only after its constructor finishes is guaranteed to
 *          see the correctly initialized value of its final field even when the
 *          reference is published through a plain field (data race); a
 *          non-final field is not guaranteed to show the constructed value but
 *          must still read as either its default value or the value assigned
 *          by the constructor.
 * @run main FinalFieldExampleRacyPublication
 */

public class FinalFieldExampleRacyPublication {
    static final class FinalFieldExample {
        final int x;
        int y;
        FinalFieldExample() {
            x = 3;
            y = 4;
        }
    }

    static FinalFieldExample f;   // plain field: publication is a data race

    public static void main(String[] args) throws Exception {
        final int ROUNDS = 1000;
        int sawDefaultY = 0;
        for (int round = 0; round < ROUNDS; round++) {
            f = null;
            final int[] seenX = new int[1];
            final int[] seenY = new int[1];
            final boolean[] seen = new boolean[1];
            Thread reader = new Thread(() -> {
                FinalFieldExample ref;
                while ((ref = f) == null) {
                    Thread.onSpinWait();
                }
                seenX[0] = ref.x;
                seenY[0] = ref.y;
                seen[0] = true;
            });
            reader.setDaemon(true);
            reader.start();
            f = new FinalFieldExample();   // published after the constructor finished
            reader.join(5000);
            if (reader.isAlive()) throw new AssertionError("round " + round + ": reader stuck");
            if (!seen[0]) throw new AssertionError("round " + round + ": reader saw no object");
            if (seenX[0] != 3) throw new AssertionError("round " + round
                    + ": final field x == " + seenX[0] + ", expected 3");
            if (seenY[0] != 0 && seenY[0] != 4) throw new AssertionError("round " + round
                    + ": non-final field y == " + seenY[0] + ", expected 0 or 4");
            if (seenY[0] == 0) sawDefaultY++;
        }
        System.out.println("PASS (non-final y observed as default 0 in " + sawDefaultY
                + " of " + ROUNDS + " rounds)");
    }
}
