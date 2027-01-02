/*
 * @test
 * @summary JLS 9.4.1.2 (Java SE 8): it is a compile-time error if a default
 *          method is override-equivalent with a non-private method of the
 *          class Object.
 * @compile/fail/ref=DefaultMethodCannotOverrideObjectMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DefaultMethodCannotOverrideObjectMethod.java
 */

interface DefaultMethodCannotOverrideObjectMethod {
    default String toString() { return ""; }   // error: default method overrides Object member
}
