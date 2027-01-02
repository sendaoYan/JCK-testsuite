/*
 * @test
 * @summary JLS 14.3: it is a compile-time error if a direct superinterface of
 *          a local class is sealed.
 * @compile/fail/ref=LocalClassExtendsSealedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LocalClassExtendsSealedFail.java
 */

sealed interface S permits Impl { }
final class Impl implements S { }

class LocalClassExtendsSealedFail {
    void m() {
        class L implements S { }
    }
}
