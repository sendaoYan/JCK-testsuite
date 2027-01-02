/*
 * @test
 * @summary JLS 15.12.2.1 (Java SE 8): a generic method is potentially
 *          applicable only if "the number of type arguments is equal to the
 *          number of type parameters of the method."
 * @compile/fail/ref=ExplicitTypeArgCountMismatch.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ExplicitTypeArgCountMismatch.java
 */

class ExplicitTypeArgCountMismatch {
    static <T> T id(T x) { return x; }

    String s() {
        return this.<String, Integer>id("s");   // error: wrong number of type arguments; required: 1
    }
}
