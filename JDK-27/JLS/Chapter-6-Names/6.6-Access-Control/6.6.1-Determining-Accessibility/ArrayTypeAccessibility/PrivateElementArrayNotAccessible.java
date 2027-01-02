/*
 * @test
 * @summary JLS 6.6.1: an array type is accessible if and only if its element
 *          type is accessible. An array whose element type is a private nested
 *          class is therefore not accessible from another top-level class.
 * @compile/fail/ref=PrivateElementArrayNotAccessible.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PrivateElementArrayNotAccessible.java
 */

class Holder {
    private static class P {}
    public static P[] arr = new P[1];
}

class PrivateElementArrayNotAccessible {
    Holder.P[] a = Holder.arr;   // error: element type Holder.P is private
}
