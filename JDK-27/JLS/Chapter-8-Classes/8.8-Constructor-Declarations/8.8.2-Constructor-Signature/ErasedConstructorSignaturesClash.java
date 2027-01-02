/*
 * @test
 * @summary JLS 8.8.2: it is a compile-time error to declare two constructors
 *          whose signatures have the same erasure.
 * @compile/fail/ref=ErasedConstructorSignaturesClash.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ErasedConstructorSignaturesClash.java
 */
class ErasedConstructorSignaturesClash {
    ErasedConstructorSignaturesClash(int x) {}
    <T> ErasedConstructorSignaturesClash(T t) {}   // erasure (Object) clashes with (Object)
    ErasedConstructorSignaturesClash(Object o) {}
}
