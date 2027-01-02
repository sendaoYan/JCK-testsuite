/*
 * @test
 * @summary JLS 15.12.2.1/15.12.2.2: a method is applicable only if every
 *          explicitly provided type argument satisfies the declared type
 *          parameter bound; String does not conform to Number, so the
 *          invocation is a compile-time error.
 * @compile/fail/ref=ExplicitTypeArgumentOutOfBounds.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ExplicitTypeArgumentOutOfBounds.java
 */

class ExplicitTypeArgumentOutOfBounds {
    <T extends Number> void m(T t) { }
    void test() {
        this.<String>m("x");
    }
}
