/*
 * @test
 * @summary JLS 15.9.3: if there is no unique most-specific constructor that
 *          is applicable and accessible, a compile-time error occurs. For
 *          P(int,long) and P(long,int), new P(1, 1) is ambiguous.
 * @compile/fail/ref=AmbiguousConstructor.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AmbiguousConstructor.java
 */

class P { P(int a, long b) { } P(long a, int b) { } }

class AmbiguousConstructor {
    Object o = new P(1, 1);
}
