/*
 * @test
 * @summary JLS 12.2.1: a loading error is reported as an instance of a subclass
 *          of LinkageError at a point that uses the requested class; a class or
 *          interface that would be its own superinterface cannot be loaded and
 *          throws ClassCircularityError.
 * @compile ClassCircularityErrorOnLoad.java CircularA.jasm CircularB.jasm
 * @run main ClassCircularityErrorOnLoad
 */

public class ClassCircularityErrorOnLoad {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        boolean threw = false;
        try {
            Class.forName("CircularA");
        } catch (ClassCircularityError e) {
            threw = true;
            check(e instanceof LinkageError, "ClassCircularityError is a LinkageError");
        }
        check(threw, "mutually extending interfaces rejected with ClassCircularityError");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
