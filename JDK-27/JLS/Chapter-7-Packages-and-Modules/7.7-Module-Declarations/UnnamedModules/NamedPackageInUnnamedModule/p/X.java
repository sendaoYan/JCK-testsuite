package p;

public class X {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        Module m = X.class.getModule();
        check(!m.isNamed(), "ordinary unit in named package is associated with unnamed module");
        check(m.getName() == null, "unnamed module has no name");
        check(m.isExported("p"), "unnamed module exports package p");
        check(m.isOpen("p"), "unnamed module opens package p");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
