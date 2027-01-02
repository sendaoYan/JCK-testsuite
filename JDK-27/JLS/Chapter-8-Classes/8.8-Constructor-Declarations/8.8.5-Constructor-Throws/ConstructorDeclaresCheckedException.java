/*
 * @test
 * @summary JLS 8.8.5: a constructor may declare checked exceptions in its
 *          throws clause; callers must handle them like exceptions of a method.
 * @run main ConstructorDeclaresCheckedException
 */

class ConstructorDeclaresCheckedException {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    final String s;

    ConstructorDeclaresCheckedException(boolean fail) throws java.io.IOException {
        if (fail) throw new java.io.IOException("fail");
        s = "ok";
    }

    public static void main(String[] args) {
        try {
            new ConstructorDeclaresCheckedException(true);
            throw new AssertionError("expected IOException");
        } catch (java.io.IOException expected) {
            check("fail".equals(expected.getMessage()), "declared IOException propagated");
        }
        try {
            ConstructorDeclaresCheckedException c = new ConstructorDeclaresCheckedException(false);
            check("ok".equals(c.s), "normal construction completes");
        } catch (java.io.IOException unexpected) {
            throw new AssertionError("unexpected IOException: " + unexpected);
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
