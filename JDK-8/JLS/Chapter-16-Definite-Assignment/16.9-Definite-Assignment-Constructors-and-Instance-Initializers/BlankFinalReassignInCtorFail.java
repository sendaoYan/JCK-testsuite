/*
 * @test
 * @summary JLS 16.9 (Java SE 8): a blank final instance field is definitely
 *          unassigned only before the leftmost instance initializer; once an
 *          instance initializer assigns it, assigning it again in a constructor
 *          is a compile-time error.
 * @compile/fail/ref=BlankFinalReassignInCtorFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BlankFinalReassignInCtorFail.java
 */

class BlankFinalReassignInCtorFail {
    final int x;
    { x = 1; }   // instance initializer assigns x
    BlankFinalReassignInCtorFail() {
        x = 2;   // error: variable x might already have been assigned
    }
}
