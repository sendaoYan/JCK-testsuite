/*
 * @test
 * @summary JLS 5.5.1 (Java SE 8): for an intersection target type T1 & ... & Tn
 *          it is a compile-time error if there exists a Ti such that S cannot
 *          be cast to Ti.
 * @compile/fail/ref=IntersectionTypeCastNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US IntersectionTypeCastNegative.java
 */

class IntersectionTypeCastNegative {
    void m(CharSequence cs) {
        Object a = (Runnable & java.io.Serializable) "x";   // String cannot be cast to Runnable
        Object b = (Integer & Runnable) cs;                 // CharSequence cannot be cast to Integer
    }
}
