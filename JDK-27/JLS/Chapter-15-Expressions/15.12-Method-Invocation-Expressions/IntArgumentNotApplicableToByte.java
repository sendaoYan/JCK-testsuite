/*
 * @test
 * @summary JLS 15.12.2.1/15.12.2.2: an int argument is not compatible in a
 *          strict invocation context with a byte parameter (narrowing is not
 *          allowed), so the method is not applicable and the invocation is a
 *          compile-time error.
 * @compile/fail/ref=IntArgumentNotApplicableToByte.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US IntArgumentNotApplicableToByte.java
 */

class Color { void setColor(byte b) { } }

class IntArgumentNotApplicableToByte {
    void test(Color cp) {
        cp.setColor(37);
    }
}
