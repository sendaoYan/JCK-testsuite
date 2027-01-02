/*
 * @test
 * @summary JLS 6.5.7.1 / 15.12.2.5 (Java SE 27): an invocation is a compile-time
 *          error if no applicable method is the most specific (e.g. two
 *          overloads that are equally specific for the argument types).
 * @compile/fail/ref=AmbiguousMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AmbiguousMethod.java
 */

class AmbiguousMethod {
    static void f(int i, Integer j) { }
    static void f(Integer i, int j) { }

    static void test() {
        f(1, 2);   // error: reference to f is ambiguous
    }
}
