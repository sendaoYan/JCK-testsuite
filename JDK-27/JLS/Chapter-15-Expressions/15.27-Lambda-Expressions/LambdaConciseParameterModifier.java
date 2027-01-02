/*
 * @test
 * @summary JLS 15.27.1: a concise parameter specifier consists of only an identifier or _; it may not be declared final or annotated, so (final x) is a compile-time error.
 * @compile/fail/ref=LambdaConciseParameterModifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaConciseParameterModifier.java
 */

import java.util.function.Function;

class LambdaConciseParameterModifier {
    Function<Integer, Integer> f = (final x) -> 1;
}
