/*
 * @test
 * @summary JLS 15.12.2.3 (Java SE 8): when explicit type arguments are
 *          provided to a generic method, each explicit type argument Ul must
 *          satisfy Ul <: Bl (the declared bound of the type parameter);
 *          otherwise the method is not applicable and a compile-time error
 *          occurs.
 * @compile/fail/ref=ExplicitTypeArgViolatesBound.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ExplicitTypeArgViolatesBound.java
 */

class ExplicitTypeArgViolatesBound {
    <T extends Number> void m(T t) { }

    void call() {
        this.<String>m("x");   // error: String is not within bounds of T extends Number
    }
}
