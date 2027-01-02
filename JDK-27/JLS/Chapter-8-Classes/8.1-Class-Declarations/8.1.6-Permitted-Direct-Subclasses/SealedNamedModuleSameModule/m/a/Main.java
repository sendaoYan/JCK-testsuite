package a;

public class Main {
    public static void main(String[] args) {
        if (!S.class.isSealed()) throw new AssertionError("S must be sealed");
        Object o = new b.T();
        if (!(o instanceof S)) throw new AssertionError("T extends S");
        Class<?>[] permitted = S.class.getPermittedSubclasses();
        if (permitted == null || permitted.length != 1 || permitted[0] != b.T.class)
            throw new AssertionError("permitted subclasses");
        System.out.println("PASS");
    }
}
