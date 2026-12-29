/*
 * @test
 * @summary JLS 16.8: a blank final static field that is never assigned in a static
 *          initializer (or field initializer) is a compile-time error.
 * @compile/fail/ref=BlankFinalStaticFieldUnassignedFail.out -XDrawDiagnostics BlankFinalStaticFieldUnassignedFail.java
 */

class BlankFinalStaticFieldUnassignedFail {
    static final int V;   // error: variable V might not have been initialized
}
