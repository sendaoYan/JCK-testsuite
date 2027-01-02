/*
 * @test
 * @summary JLS 15.8.2: in a class literal TypeName.class, TypeName must
 *          denote a type, and a type variable cannot be used; T.class is a
 *          compile-time error.
 * @compile/fail/ref=ClassLiteralTypeVariable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ClassLiteralTypeVariable.java
 */

class ClassLiteralTypeVariable<T> {
    Class<?> m() { return T.class; }
}
