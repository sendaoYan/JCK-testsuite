/*
 * @test
 * @summary JLS 15.12.2: method applicability is determined in three phases --
 *          phase 1 strict invocation, phase 2 loose invocation, and phase 3
 *          variable arity invocation; if no applicable method is found in any
 *          phase, the method invocation is a compile-time error.
 * @compile/fail/ref=NoApplicableMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NoApplicableMethod.java
 */

class NoApplicableMethod {
    static int m(int x) { return x; }
    void test() {
        m("not an int");   // error: no suitable method found for m(String)
    }
}
