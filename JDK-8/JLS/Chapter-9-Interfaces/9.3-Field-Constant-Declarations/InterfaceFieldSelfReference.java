/*
 * @test
 * @summary JLS 9.3.1 (Java SE 8), Example 9.3.1-1: it is a compile-time error
 *          if the initializer of an interface field uses the simple name of the
 *          same field.
 * @compile/fail/ref=InterfaceFieldSelfReference.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceFieldSelfReference.java
 */

interface InterfaceFieldSelfReference {
    int k = k + 1;   // error: self-reference in initializer
}
