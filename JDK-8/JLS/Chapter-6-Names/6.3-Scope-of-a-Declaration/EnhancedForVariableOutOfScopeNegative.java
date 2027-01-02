/*
 * @test
 * @summary JLS 6.3 (Java SE 8): the scope of a local variable declared in the
 *          FormalParameter part of an enhanced for statement is the contained
 *          statement only, so the variable is not in scope after the loop.
 * @compile/fail/ref=EnhancedForVariableOutOfScopeNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnhancedForVariableOutOfScopeNegative.java
 */

class EnhancedForVariableOutOfScopeNegative {
    void m(String[] a) {
        for (String s : a) { }
        Object o = s;   // error: cannot find symbol variable s
    }
}
