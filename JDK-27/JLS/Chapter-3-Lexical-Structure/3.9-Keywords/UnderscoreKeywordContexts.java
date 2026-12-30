/*
 * @test
 * @summary JLS 3.9: the underscore _ is a reserved name and may not be used as a
 *          field name, method name, or type name. (As a local variable with an
 *          initializer it is an unnamed variable, which is legal in this release.)
 * @compile/fail/ref=UnderscoreKeywordContexts.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnderscoreKeywordContexts.java
 */
public class UnderscoreKeywordContexts {
    int _ = 1;          // field name: illegal
    void _() {}         // method name: illegal
    class _ {}          // nested type name: illegal
}
