/*
 * @test
 * @summary JLS 7.7: a module declaration may be preceded by annotations
 *          ({Annotation} [open] module ...); the Deprecated annotation on a
 *          module declaration is retained at run time on the Module object.
 * @build m/*
 * @run main Test
 */

public class Test {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        Module m = Class.forName("p.Main").getModule();
        check("m".equals(m.getName()), "module name");
        check(m.getAnnotation(Deprecated.class) != null, "module annotation present");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
