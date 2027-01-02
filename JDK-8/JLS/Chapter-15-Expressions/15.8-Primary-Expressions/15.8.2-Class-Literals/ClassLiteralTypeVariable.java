/*
 * @test
 * @summary JLS 15.8.2 (Java SE 8): "It is a compile-time error if the named
 *          type is a type variable (§4.4) ..."
 * @compile/fail/ref=ClassLiteralTypeVariable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ClassLiteralTypeVariable.java
 */

class ClassLiteralTypeVariable {
    <T> void m() {
        Class<?> c = T.class;   // error: cannot select from a type variable
    }
}
