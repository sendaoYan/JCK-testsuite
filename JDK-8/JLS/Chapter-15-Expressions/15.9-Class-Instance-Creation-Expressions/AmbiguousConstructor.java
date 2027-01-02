/*
 * @test
 * @summary JLS 15.9.3 (Java SE 8): "If there is no unique most-specific
 *          constructor that is both applicable and accessible, then a
 *          compile-time error occurs (as in method invocations)."
 * @compile/fail/ref=AmbiguousConstructor.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AmbiguousConstructor.java
 */

class AmbiguousCtor {
    AmbiguousCtor(int a, long b) { }
    AmbiguousCtor(long a, int b) { }
}

class AmbiguousConstructor {
    Object o = new AmbiguousCtor(1, 1);   // error: reference to AmbiguousCtor is ambiguous
}
