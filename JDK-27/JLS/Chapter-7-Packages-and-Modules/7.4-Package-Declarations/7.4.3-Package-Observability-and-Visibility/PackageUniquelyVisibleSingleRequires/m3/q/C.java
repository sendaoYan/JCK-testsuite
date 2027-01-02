package q;

import p.A;

public class C {
    public static void main(String[] args) {
        A a = new A();
        if (!"p.A".equals(a.getClass().getName())) throw new AssertionError("A not accessible");
        System.out.println("PASS");
    }
}
