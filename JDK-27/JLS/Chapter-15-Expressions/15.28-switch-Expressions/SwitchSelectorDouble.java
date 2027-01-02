/*
 * @test
 * @summary JLS 15.28: the type of a switch expression's selector expression
 *          must be char, byte, short, int, or a reference type. In JDK 27 a
 *          double selector is gated behind the preview primitive-patterns
 *          feature, so without --enable-preview it is a compile-time error.
 * @compile/fail/ref=SwitchSelectorDouble.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SwitchSelectorDouble.java
 */

class SwitchSelectorDouble {
    Object f(double x) {
        return switch (x) { default -> 1; };
    }
}
