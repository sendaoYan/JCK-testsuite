/*
 * @test
 * @summary JLS 9.6.4.6: a Java compiler must not produce a deprecation warning
 *          when an ordinarily deprecated program element is used within a
 *          declaration that is itself deprecated.
 * @compile -Xlint:deprecation,removal -Werror DeprecatedUseInDeprecatedDeclaration.java
 */

@Deprecated
class OldApi {}

@Deprecated
class NewApi {
    void m() {
        new OldApi();
    }
}
