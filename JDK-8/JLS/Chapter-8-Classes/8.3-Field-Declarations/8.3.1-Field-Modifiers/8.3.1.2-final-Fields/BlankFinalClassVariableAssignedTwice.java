/*
 * @test
 * @summary JLS 8.3.1.2 / 16.8 (Java SE 8): a blank final class variable must be
 *          definitely assigned by a static initializer; assigning it a second
 *          time is a compile-time error because it might already be assigned.
 * @compile/fail/ref=BlankFinalClassVariableAssignedTwice.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BlankFinalClassVariableAssignedTwice.java
 */
class BlankFinalClassVariableAssignedTwice {
    static final int x;
    static {
        x = 1;
        x = 2;   // error: variable x might already have been assigned
    }
}
