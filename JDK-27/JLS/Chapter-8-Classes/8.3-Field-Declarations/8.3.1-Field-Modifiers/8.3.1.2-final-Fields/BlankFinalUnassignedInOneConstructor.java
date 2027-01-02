/*
 * @test
 * @summary JLS 8.3.1.2: a blank final instance variable must be definitely
 *          assigned at the end of every constructor; leaving it unassigned in
 *          one of several constructors is a compile-time error.
 * @compile/fail/ref=BlankFinalUnassignedInOneConstructor.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BlankFinalUnassignedInOneConstructor.java
 */

class BlankFinalUnassignedInOneConstructor {
    final int x;
    BlankFinalUnassignedInOneConstructor() { x = 1; }
    BlankFinalUnassignedInOneConstructor(int i) { }   // error: variable x might not have been initialized
}
