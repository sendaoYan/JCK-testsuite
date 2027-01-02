package q;

import module mone;

public class C {
    public static void main(String[] args) {
        A1 a1 = new A1();
        A2 a2 = new A2();
        A10 a10 = new A10();
        if (!"p1.A1".equals(a1.getClass().getName())
                || !"p2.A2".equals(a2.getClass().getName())
                || !"p10.A10".equals(a10.getClass().getName()))
            throw new AssertionError("imported types not available");
        System.out.println("PASS");
    }
}
