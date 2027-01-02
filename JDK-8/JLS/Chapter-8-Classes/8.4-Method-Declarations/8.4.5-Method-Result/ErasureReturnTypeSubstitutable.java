/*
 * @test
 * @summary JLS 8.4.5 (Java SE 8): when a method does not have the same
 *          signature as the overridden method, its return type R1 is
 *          return-type-substitutable for R2 if R1 = |R2|, the erasure of R2;
 *          Object is the erasure of the type variable T. Overriding with R1
 *          not a subtype of R2 produces a compile-time unchecked warning.
 * @compile/fail/ref=ErasureReturnTypeSubstitutable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US -Xlint:unchecked -Werror ErasureReturnTypeSubstitutable.java
 */
class A {
    <T> T m() { return null; }
}
class B extends A {
    Object m() { return null; }   // unchecked override warning
}
