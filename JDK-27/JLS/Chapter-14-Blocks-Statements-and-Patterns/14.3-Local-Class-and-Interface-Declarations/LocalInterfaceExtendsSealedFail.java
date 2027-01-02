/*
 * @test
 * @summary JLS 14.3: it is a compile-time error if a direct superinterface of
 *          a local interface is sealed.
 * @compile/fail/ref=LocalInterfaceExtendsSealedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LocalInterfaceExtendsSealedFail.java
 */

sealed interface S permits Impl { }
final class Impl implements S { }

class LocalInterfaceExtendsSealedFail {
    void m() {
        interface L extends S { }
    }
}
