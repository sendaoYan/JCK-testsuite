/*
 * @test
 * @summary JLS 4.5 (Java SE 8): a parameterized type is well-formed only if
 *          each type argument is within the bound of the corresponding type
 *          parameter; Seq<String> violates T extends Number.
 * @compile/fail/ref=TypeArgumentNotWithinBound.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TypeArgumentNotWithinBound.java
 */

class Seq<T extends Number> {}

class TypeArgumentNotWithinBound {
    Seq<String> s;
}
