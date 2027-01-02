/*
 * @test
 * @summary JLS 15.13.1 (Java SE 8): for C::size, the first search finds an
 *          applicable static method size(Object) and the second search finds
 *          an applicable non-static method size(), so there is no
 *          compile-time declaration and a compile-time error occurs.
 * @compile/fail/ref=MethodReferenceInstanceStaticAmbiguous.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodReferenceInstanceStaticAmbiguous.java
 */

interface MrefFun<T, R> {
    R apply(T t);
}

class MrAmbC {
    int size() { return 0; }
    static int size(Object a) { return 0; }
}

class MethodReferenceInstanceStaticAmbiguous {
    void test() {
        MrefFun<MrAmbC, Integer> f = MrAmbC::size;   // error: ambiguous (instance size() or static size(Object))
    }
}
