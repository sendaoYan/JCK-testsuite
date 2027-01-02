/*
 * @test
 * @summary JLS 14.20.3 (Java SE 8): the type of a variable declared in a
 *          resource specification must be a subtype of AutoCloseable, or a
 *          compile-time error occurs.
 * @compile/fail/ref=TryResourceNotAutoCloseableFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TryResourceNotAutoCloseableFail.java
 */

class TryResourceNotAutoCloseableFail {
    void m() {
        try (Object o = new Object()) {   // error: Object is not AutoCloseable
        }
    }
}
