/*
 * @test
 * @summary JLS 14.11: the selector expression of a switch statement may not have
 *          type float. In JDK 27 this is rejected as a disabled preview feature
 *          (JEP 507, primitive types in patterns and switch).
 * @compile/fail/ref=SwitchFloatCompatibilityFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SwitchFloatCompatibilityFail.java
 */

class SwitchFloatCompatibilityFail {
    void m(float v) {
        switch (v) {        // error: primitive-pattern switch selector is preview in JDK 27
            case 1.0f: break;
        }
    }
}
