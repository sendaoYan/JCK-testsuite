/*
 * @test
 * @summary JLS 8.1.1.3 / 8.4.3.5 / 8.4.8.1: the strictfp modifier on classes and
 *          methods is obsolete; its presence or absence has no effect at
 *          compile time or run time, and a method that is not strictfp may
 *          override a strictfp method (and vice versa).
 * @run main StrictfpNoEffect
 */

strictfp class StrictfpHolder {
    double half() { return 1.0 / 3.0; }
    strictfp double sum() { return 0.1 + 0.2; }
    strictfp double mul() { return 1.0e308 * 1.1; }
}

class PlainHolder {
    double half() { return 1.0 / 3.0; }
    double sum() { return 0.1 + 0.2; }
    double mul() { return 1.0e308 * 1.1; }
}

class StrictfpBase {
    strictfp double value() { return 1.0 / 7.0; }
}

class NonStrictfpSub extends StrictfpBase {
    @Override double value() { return 1.0 / 7.0; }   // non-strictfp overrides strictfp
}

class PlainBase {
    double value() { return 1.0 / 7.0; }
}

class StrictfpSub extends PlainBase {
    @Override strictfp double value() { return 1.0 / 7.0; }   // strictfp overrides non-strictfp
}

public class StrictfpNoEffect {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) {
        StrictfpHolder sh = new StrictfpHolder();
        PlainHolder ph = new PlainHolder();
        check(Double.doubleToRawLongBits(sh.half()) == Double.doubleToRawLongBits(ph.half()),
              "1.0/3.0 bit-identical with and without strictfp");
        check(Double.doubleToRawLongBits(sh.sum()) == Double.doubleToRawLongBits(ph.sum()),
              "0.1+0.2 bit-identical with and without strictfp");
        check(Double.doubleToRawLongBits(sh.mul()) == Double.doubleToRawLongBits(ph.mul()),
              "1.0e308*1.1 bit-identical with and without strictfp");
        check(Double.doubleToRawLongBits(new NonStrictfpSub().value())
                == Double.doubleToRawLongBits(new StrictfpBase().value()),
              "non-strictfp override yields same value as strictfp method");
        check(Double.doubleToRawLongBits(new StrictfpSub().value())
                == Double.doubleToRawLongBits(new PlainBase().value()),
              "strictfp override yields same value as non-strictfp method");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
