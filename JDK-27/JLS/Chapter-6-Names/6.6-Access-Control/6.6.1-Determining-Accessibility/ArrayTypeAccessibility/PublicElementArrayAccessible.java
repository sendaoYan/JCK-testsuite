/*
 * @test
 * @summary JLS 6.6.1: an array type is accessible if and only if its element
 *          type is accessible. An array whose element type is a public nested
 *          class is accessible from another top-level class.
 * @run main PublicElementArrayAccessible
 */

class ArrayHolder {
    public static class Pub { int v = 7; }
    public static Pub[] arr = { new Pub() };
}

public class PublicElementArrayAccessible {
    public static void main(String[] args) {
        ArrayHolder.Pub[] a = ArrayHolder.arr;
        if (a.length != 1 || a[0].v != 7) throw new AssertionError("public element array accessible");
        System.out.println("PASS");
    }
}
