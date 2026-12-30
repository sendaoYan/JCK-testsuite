/*
 * @test
 * @summary JLS 8.3.1.2 (Java SE 8): a blank final instance variable must be definitely
 *          assigned at the end of every constructor of the class.
 * @compile/fail/ref=BlankFinalInstanceVariableUnassigned.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BlankFinalInstanceVariableUnassigned.java
 */

class BlankFinalInstanceVariableUnassigned {
    final int x;
    BlankFinalInstanceVariableUnassigned() {}   // error: x might not be initialized
}
