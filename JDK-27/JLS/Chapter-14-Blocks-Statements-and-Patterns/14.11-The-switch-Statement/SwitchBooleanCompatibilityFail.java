/*
 * @test
 * @summary JLS 14.11: the selector expression of a switch statement may not have
 *          type boolean. In JDK 27 this is rejected as a disabled preview
 *          feature (JEP 507, primitive types in patterns and switch).
 * @compile/fail/ref=SwitchBooleanCompatibilityFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SwitchBooleanCompatibilityFail.java
 */

class SwitchBooleanCompatibilityFail {
    void m(boolean v) {
        switch (v) {        // error: primitive-pattern switch selector is preview in JDK 27
            case true: break;
        }
    }
}
