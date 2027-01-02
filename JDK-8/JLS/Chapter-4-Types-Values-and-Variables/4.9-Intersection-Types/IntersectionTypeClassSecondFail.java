/*
 * @test
 * @summary JLS 4.9 (Java SE 8): in an intersection type T1 & ... & Tn, a
 *          class type may only appear as the first constituent; Integer in
 *          (String & Integer) is a class appearing as a secondary bound,
 *          which is a compile-time error.
 * @compile/fail/ref=IntersectionTypeClassSecondFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US IntersectionTypeClassSecondFail.java
 */

class IntersectionTypeClassSecondFail {
    void m(Object o) {
        String s = (String & Integer) o;
    }
}
