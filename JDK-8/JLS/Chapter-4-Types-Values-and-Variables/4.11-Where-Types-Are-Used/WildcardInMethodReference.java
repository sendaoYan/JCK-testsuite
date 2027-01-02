/*
 * @test
 * @summary JLS 4.11 (Java SE 8): a method reference expression may not use a
 *          type with wildcard type arguments as the class type to construct;
 *          ArrayList<?>::new is a compile-time error.
 * @compile/fail/ref=WildcardInMethodReference.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WildcardInMethodReference.java
 */

import java.util.ArrayList;
import java.util.function.Supplier;

class WildcardInMethodReference {
    Supplier<ArrayList<?>> s = ArrayList<?>::new;
}
