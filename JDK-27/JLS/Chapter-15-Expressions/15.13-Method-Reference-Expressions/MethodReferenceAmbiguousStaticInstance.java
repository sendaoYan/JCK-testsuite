/*
 * @test
 * @summary JLS 15.13.1: for ReferenceType::Identifier two searches (one for
 *          the static interpretation and one for the instance interpretation)
 *          are performed. If the first search yields a static method and the
 *          second yields a non-static method, there is no compile-time
 *          declaration and the method reference is a compile-time error.
 * @compile/fail/ref=MethodReferenceAmbiguousStaticInstance.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodReferenceAmbiguousStaticInstance.java
 */

import java.util.function.Function;

interface Fun<T, R> { R apply(T arg); }

class AmbiguousTarget {
    int size() { return 0; }
    static int size(Object arg) { return 0; }
}

class MethodReferenceAmbiguousStaticInstance {
    void test() {
        Fun<AmbiguousTarget, Integer> f = AmbiguousTarget::size;
    }
}
