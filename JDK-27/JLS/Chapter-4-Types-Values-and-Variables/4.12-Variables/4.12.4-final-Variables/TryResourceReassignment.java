/*
 * @test
 * @summary JLS 4.12.4: a local variable declared as a resource of a
 *          try-with-resources statement is implicitly final, so assigning to
 *          it is a compile-time error.
 * @compile/fail/ref=TryResourceReassignment.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TryResourceReassignment.java
 */

public class TryResourceReassignment {
    void m() throws Exception {
        try (AutoCloseable r = () -> {}) {
            r = null;
        }
    }
}
