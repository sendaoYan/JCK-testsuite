/*
 * @test
 * @summary JLS 5.1.5: a widening reference conversion exists only when the
 *          source type is a subtype of the target type; Object is not a
 *          subtype of String, so assigning an Object to a String variable is a
 *          compile-time error.
 * @compile/fail/ref=ObjectToStringNotWidening.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ObjectToStringNotWidening.java
 */

class ObjectToStringNotWidening {
    void m() {
        Object x = "str";
        String y = x;   // error: Object is not a subtype of String
    }
}
