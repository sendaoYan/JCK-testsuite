package q;

public class Use {
    public static void main(String[] args) {
        p.I.C c = new p.I.C();
        if (c.v() != 7)
            throw new AssertionError("v(): " + c.v());
        System.out.println("PASS");
    }
}
