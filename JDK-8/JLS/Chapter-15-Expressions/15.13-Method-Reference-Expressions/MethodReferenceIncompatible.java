/*
 * @test
 * @summary JLS 15.13 (Java SE 8): a method reference must be congruent with the
 *          function type of its target; otherwise it is a compile-time error.
 * @compile/fail/ref=MethodReferenceIncompatible.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodReferenceIncompatible.java
 */

import java.util.function.Function;

class MethodReferenceIncompatible {
    void test() {
        Function<Integer, String> f = String::length;   // error: incompatible types (String->int vs Integer->String)
    }
}
