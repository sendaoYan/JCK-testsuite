/*
 * @test
 * @summary JLS 8.8.7.1 (Java SE 8): an explicit constructor invocation statement
 *          may not use this in an expression.
 * @compile/fail/ref=ConstructorCannotUseThisInInvocation.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConstructorCannotUseThisInInvocation.java
 */

class SuperThis { SuperThis(int x) {} }

class ConstructorCannotUseThisInInvocation extends SuperThis {
    int id;
    ConstructorCannotUseThisInInvocation() {
        super(this.id);   // error: cannot reference this before supertype constructor has been called
    }
}
