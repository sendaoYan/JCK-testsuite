/*
 * @test
 * @summary JLS 8.9.1: the class body of an enum constant implicitly declares
 *          an anonymous class, and anonymous classes cannot contain
 *          constructors.
 * @compile/fail/ref=EnumConstantBodyCannotDeclareConstructor.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumConstantBodyCannotDeclareConstructor.java
 */

enum EnumConstantBodyCannotDeclareConstructor {
    A {
        EnumConstantBodyCannotDeclareConstructor() {}   // error: constructor not allowed
    }
}
