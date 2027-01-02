/*
 * @test
 * @summary JLS 14.11: the selector expression of a switch statement may not have
 *          type boolean, long, float or double. In JDK 27 these selector types
 *          are a preview feature (JEP 507, primitive types in patterns and
 *          switch), so javac without --enable-preview rejects them with
 *          compiler.err.preview.feature.disabled.plural. When JEP 507 becomes
 *          final this negative test must become a positive test that a long
 *          selector is accepted.
 * @compile/fail/ref=SwitchCompatibilityFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SwitchCompatibilityFail.java
 */

class SwitchCompatibilityFail {
    void m(long v) {
        switch (v) {        // error: primitive-pattern switch selector is preview in JDK 27
            case 1L: break;
        }
    }
}
