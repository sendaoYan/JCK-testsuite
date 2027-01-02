/*
 * @test
 * @summary JLS 14.11: the selector expression of a switch statement may not have
 *          type double. In JDK 27 this is rejected as a disabled preview feature
 *          (JEP 507, primitive types in patterns and switch).
 * @compile/fail/ref=SwitchDoubleCompatibilityFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SwitchDoubleCompatibilityFail.java
 */

class SwitchDoubleCompatibilityFail {
    void m(double v) {
        switch (v) {        // error: primitive-pattern switch selector is preview in JDK 27
            case 1.0: break;
        }
    }
}
