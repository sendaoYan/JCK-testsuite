/*
 * @test
 * @summary JLS 15.13.1 (Java SE 8): the instance/static ambiguity of C::size
 *          "cannot be resolved by providing an applicable instance method
 *          which is more specific than an applicable static method"; adding
 *          int size(C) leaves the reference without a compile-time
 *          declaration.
 * @compile/fail/ref=MethodReferenceInstanceStaticAmbiguousWithOverload.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodReferenceInstanceStaticAmbiguousWithOverload.java
 */

interface MrefFun2<T, R> {
    R apply(T t);
}

class MrAmbC2 {
    int size() { return 0; }
    static int size(Object a) { return 0; }
    int size(MrAmbC2 arg) { return 0; }
}

class MethodReferenceInstanceStaticAmbiguousWithOverload {
    void test() {
        MrefFun2<MrAmbC2, Integer> f = MrAmbC2::size;   // error: still ambiguous
    }
}
