/*
 * @test
 * @summary JLS 8.8.2 (Java SE 8): it is a compile-time error to declare two
 *          constructors whose signatures have the same erasure.
 * @compile/fail/ref=ErasedConstructorSignaturesClash.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ErasedConstructorSignaturesClash.java
 */

class ErasedConstructorSignaturesClash {
    ErasedConstructorSignaturesClash(java.util.List<String> l) {}
    ErasedConstructorSignaturesClash(java.util.List<Integer> l) {}   // error: same erasure
}
