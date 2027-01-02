/*
 * @test
 * @summary JLS 15.28: the type of a switch expression's selector expression
 *          must be char, byte, short, int, or a reference type. In JDK 27 a
 *          boolean selector is gated behind the preview primitive-patterns
 *          feature, so without --enable-preview it is a compile-time error.
 * @compile/fail/ref=SwitchSelectorBoolean.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SwitchSelectorBoolean.java
 */

class SwitchSelectorBoolean {
    Object f(boolean x) {
        return switch (x) { default -> 1; };
    }
}
