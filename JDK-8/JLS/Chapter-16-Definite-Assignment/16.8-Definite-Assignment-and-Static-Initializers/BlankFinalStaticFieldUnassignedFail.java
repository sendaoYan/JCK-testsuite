/*
 * @test
 * @summary JLS 8.3.1.2 / 16.8 (Java SE 8): a blank final static field that has no
 *          initializer and is never assigned is reported by the default
 *          constructor check as not initialized in the default constructor.
 * @compile/fail/ref=BlankFinalStaticFieldUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BlankFinalStaticFieldUnassignedFail.java
 */

class BlankFinalStaticFieldUnassignedFail {
    static final int V;   // error: variable V not initialized in the default constructor
}
