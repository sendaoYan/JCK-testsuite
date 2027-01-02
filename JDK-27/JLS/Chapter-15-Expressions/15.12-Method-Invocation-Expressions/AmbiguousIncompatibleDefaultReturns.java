/*
 * @test
 * @summary JLS 15.12.2.5: when all maximally specific methods have
 *          override-equivalent signatures and all are abstract or default,
 *          but none is preferred (here the return types Number and String are
 *          unrelated), the method invocation has no most specific method and
 *          is a compile-time error.
 * @compile/fail/ref=AmbiguousIncompatibleDefaultReturns.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AmbiguousIncompatibleDefaultReturns.java
 */

interface NA { default Number m() { return null; } }
interface NB { default String m() { return null; } }

class AmbiguousIncompatibleDefaultReturns implements NA, NB { }
