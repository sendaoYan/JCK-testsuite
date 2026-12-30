/*
 * @test
 * @summary JLS 16.9: a blank final instance field must be definitely assigned by
 *          the end of every constructor (or instance initializer); leaving it
 *          unassigned is a compile-time error.
 * @compile/fail/ref=BlankFinalFieldUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BlankFinalFieldUnassignedFail.java
 */

class BlankFinalFieldUnassignedFail {
    final int f;

    BlankFinalFieldUnassignedFail() {
        // f is never assigned
    }
}
