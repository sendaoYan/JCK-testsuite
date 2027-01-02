package strange;

import java.util.Vector;
import Vector.Mosquito;

public class Test {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        String v = new Vector().getClass().toString();
        String m = new Mosquito().getClass().toString();
        check("class java.util.Vector".equals(v), "Vector resolves to java.util.Vector: " + v);
        check("class Vector.Mosquito".equals(m), "Mosquito resolves to Vector.Mosquito: " + m);
        System.out.println("PASS (" + passed + " assertions)");
    }
}
