/*
 * @test
 * @summary JLS 3.9: the underscore _ is a reserved keyword and may not be used
 *          as a method name or type name. It may be used in certain
 *          declarations in place of an identifier (unnamed variables); see
 *          UnderscoreUnnamedVariable and UnderscoreReference.
 * @compile/fail/ref=UnderscoreKeywordContexts.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnderscoreKeywordContexts.java
 */
public class UnderscoreKeywordContexts {
    void _() {}         // method name: illegal
    class _ {}          // nested type name: illegal
}
