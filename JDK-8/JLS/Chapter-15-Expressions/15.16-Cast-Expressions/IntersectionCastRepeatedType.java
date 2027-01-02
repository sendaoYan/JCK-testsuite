/*
 * @test
 * @summary JLS 15.16 (Java SE 8): in an intersection cast the erasures of
 *          all listed types must be pairwise different; repeating the same
 *          interface type is a compile-time error.
 * @compile/fail/ref=IntersectionCastRepeatedType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US IntersectionCastRepeatedType.java
 */

class IntersectionCastRepeatedType {
    Object o(Object x) {
        return (java.io.Serializable & java.io.Serializable) x;   // error: repeated interface
    }
}
