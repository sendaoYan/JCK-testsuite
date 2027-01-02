/*
 * @test
 * @summary JLS 8.7: a static initializer runs when the class is initialized, in
 *          source order relative to class variable initializers, and runs once.
 * @run main StaticInitializerRunsOnce
 */

public class StaticInitializerRunsOnce {
    static int x = 1;
    static int runs = 0;
    static { runs++; x += 41; }   // runs once at class initialization, in source order

    static int touch() { return x; }

    public static void main(String[] args) throws Exception {
        if (x != 42) throw new AssertionError("x = " + x);
        if (runs != 1) throw new AssertionError("runs = " + runs);
        // Touching the class again must not re-run the initializer.
        Class.forName("StaticInitializerRunsOnce");
        touch();
        touch();
        if (runs != 1) throw new AssertionError("initializer re-ran, runs = " + runs);
        if (x != 42) throw new AssertionError("x = " + x);
        System.out.println("PASS");
    }
}
