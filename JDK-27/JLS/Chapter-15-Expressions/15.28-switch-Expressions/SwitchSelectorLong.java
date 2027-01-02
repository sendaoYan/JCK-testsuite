/*
 * @test
 * @summary JLS 15.28: the type of a switch expression's selector expression
 *          must be char, byte, short, int, or a reference type. In JDK 27 a
 *          long selector is gated behind the preview primitive-patterns
 *          feature, so without --enable-preview it is a compile-time error.
 * @compile/fail/ref=SwitchSelectorLong.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SwitchSelectorLong.java
 */

class SwitchSelectorLong {
    Object f(long x) {
        return switch (x) { default -> 1; };
    }
}
