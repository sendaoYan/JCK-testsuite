/*
 * @test
 * @summary JLS 8.9.2 (Java SE 8): it is a compile-time error if a constructor
 *          declaration in an enum declaration contains a superclass constructor
 *          invocation statement.
 * @compile/fail/ref=EnumConstructorSuperInvocation.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumConstructorSuperInvocation.java
 */

enum EnumConstructorSuperInvocation {
    A;
    EnumConstructorSuperInvocation() { super(); }   // error: cannot call super in enum constructor
}
