/*
 * @test
 * @summary JLS 15.9 (Java SE 8): "It is a compile-time error if a class
 *          instance creation expression provides type arguments to a
 *          constructor but uses the diamond form for type arguments to the
 *          class."
 * @compile/fail/ref=DiamondWithConstructorTypeArguments.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DiamondWithConstructorTypeArguments.java
 */

import java.util.ArrayList;

class DiamondWithConstructorTypeArguments {
    Object o = new <String> ArrayList<>();   // error: cannot use '<>' with explicit type parameters for constructor
}
