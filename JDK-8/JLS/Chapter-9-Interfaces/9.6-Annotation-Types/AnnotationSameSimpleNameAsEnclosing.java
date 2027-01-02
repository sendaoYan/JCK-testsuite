/*
 * @test
 * @summary JLS 9.6 (Java SE 8): it is a compile-time error if an annotation type
 *          has the same simple name as any of its enclosing classes or
 *          interfaces.
 * @compile/fail/ref=AnnotationSameSimpleNameAsEnclosing.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationSameSimpleNameAsEnclosing.java
 */

interface Outer {
    @interface Outer {}   // error: already defined
}
