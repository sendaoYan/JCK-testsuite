/*
 * @test
 * @summary JLS 6.5.6.2 Example 6.5.6.2-2 (Java SE 8): expression names may be
 *          qualified by type names, but not by parameterized types, so
 *          Foo<String>.classVar = 91 is illegal (a syntax error).
 * @compile/fail/ref=ParameterizedTypeQualifierSyntaxNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ParameterizedTypeQualifierSyntaxNegative.java
 */

class ParameterizedTypeQualifierSyntaxNegative {
    static class Foo<T> {
        public static int classVar = 42;
    }

    void m() {
        Foo<String>.classVar = 91;
    }
}
