/*
 * @test
 * @summary JLS 17.4.5: a data race on a reference to an array must not cause
 *          incorrect behavior such as reading the wrong array length; a thread
 *          that reads a non-null reference written by another thread sees an
 *          array whose length is the length it was created with.
 * @run main RacyArrayLength
 */

public class RacyArrayLength {
    static int[] a;   // plain field: publication is a data race

    public static void main(String[] args) throws Exception {
        final int ROUNDS = 200;
        for (int round = 1; round <= ROUNDS; round++) {
            a = null;
            final int len = round;
            final int[] seen = new int[1];
            Thread reader = new Thread(() -> {
                int[] arr;
                while ((arr = a) == null) {
                    Thread.onSpinWait();
                }
                seen[0] = arr.length;
            });
            reader.setDaemon(true);
            reader.start();
            a = new int[len];
            reader.join(5000);
            if (reader.isAlive()) throw new AssertionError("round " + round + ": reader stuck");
            if (seen[0] != len) throw new AssertionError("round " + round
                    + ": observed array length " + seen[0] + ", expected " + len);
        }
        System.out.println("PASS");
    }
}
