/*
 * @test
 * @summary JLS 6.4 Example 6.4-1 Test1 (Java SE 8): it is a compile-time error
 *          if the name of a local variable is used to declare a new variable
 *          within its scope; a for-statement variable may not redeclare an
 *          enclosing local variable.
 * @compile/fail/ref=ForLoopVariableRedeclarationNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ForLoopVariableRedeclarationNegative.java
 */

class ForLoopVariableRedeclarationNegative {
    void m() {
        int i;
        for (int i = 0; i < 10; i++) {   // error: variable i is already defined
            int v = i;
        }
    }
}
