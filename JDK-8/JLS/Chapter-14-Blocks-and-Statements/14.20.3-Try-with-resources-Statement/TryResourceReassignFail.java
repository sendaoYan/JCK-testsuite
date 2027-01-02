/*
 * @test
 * @summary JLS 14.20.3 (Java SE 8): a variable declared in a resource
 *          specification is implicitly declared final if it is not explicitly
 *          declared final; assigning to it in the try block is a compile-time
 *          error.
 * @compile/fail/ref=TryResourceReassignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TryResourceReassignFail.java
 */

class TryResourceReassignFail {
    static class Res implements AutoCloseable {
        public void close() { }
    }
    void m() {
        try (Res r = new Res()) {
            r = new Res();   // error: cannot assign a value to final variable r
        }
    }
}
