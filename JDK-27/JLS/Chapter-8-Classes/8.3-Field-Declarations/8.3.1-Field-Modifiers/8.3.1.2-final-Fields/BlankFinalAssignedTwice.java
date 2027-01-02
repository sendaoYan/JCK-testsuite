/*
 * @test
 * @summary JLS 8.3.1.2 / 16.9: a blank final instance variable must be
 *          definitely assigned and moreover not definitely unassigned at the
 *          end of every constructor; assigning it twice in a constructor is a
 *          compile-time error.
 * @compile/fail/ref=BlankFinalAssignedTwice.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BlankFinalAssignedTwice.java
 */

class BlankFinalAssignedTwice {
    final int x;
    BlankFinalAssignedTwice() {
        x = 1;
        x = 2;   // error: variable x might already have been assigned
    }
}
