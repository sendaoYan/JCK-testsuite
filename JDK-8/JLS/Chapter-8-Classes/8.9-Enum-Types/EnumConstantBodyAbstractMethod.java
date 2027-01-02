/*
 * @test
 * @summary JLS 8.9.1 (Java SE 8): it is a compile-time error for the class body
 *          of an enum constant to declare an abstract method.
 * @compile/fail/ref=EnumConstantBodyAbstractMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumConstantBodyAbstractMethod.java
 */

enum EnumConstantBodyAbstractMethod {
    A { abstract void m(); }   // error: class body of enum constant declares abstract method
}
