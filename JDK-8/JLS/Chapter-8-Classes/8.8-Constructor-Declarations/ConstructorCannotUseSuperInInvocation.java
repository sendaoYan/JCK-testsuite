/*
 * @test
 * @summary JLS 8.8.7.1 (Java SE 8): an explicit constructor invocation statement
 *          may not use super in an expression.
 * @compile/fail/ref=ConstructorCannotUseSuperInInvocation.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConstructorCannotUseSuperInInvocation.java
 */

class BaseSuperExpr { int id; BaseSuperExpr(int x) { id = x; } }

class ConstructorCannotUseSuperInInvocation extends BaseSuperExpr {
    ConstructorCannotUseSuperInInvocation() {
        super(super.id);   // error: cannot reference super before supertype constructor has been called
    }
}
