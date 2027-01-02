/*
 * @test
 * @summary JLS 8.9.1: an instance method declared in an enum constant's class
 *          body may be invoked outside the enclosing enum class only if it
 *          overrides an accessible method of the enclosing enum class.
 * @compile/fail/ref=EnumConstantBodyMethodNotAccessible.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumConstantBodyMethodNotAccessible.java
 */

enum Op {
    A {
        void extra() {}
    }
}

class EnumConstantBodyMethodNotAccessible {
    void m() {
        Op.A.extra();   // error: extra() is not accessible (not an override)
    }
}
