/*
 * @test
 * @summary JLS 9.8 (Java SE 8): an intersection type used as a functional
 *          interface type may combine a functional interface with marker
 *          interfaces, but an intersection with two non-marker functional
 *          interfaces (Runnable and Comparable) is not a functional interface
 *          and cannot be the target type of a lambda.
 * @compile/fail/ref=IntersectionTwoFunctionalInterfaces.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US IntersectionTwoFunctionalInterfaces.java
 */

class IntersectionTwoFunctionalInterfaces {
    Object o = (Runnable & java.io.Serializable & Comparable) () -> {};
}
