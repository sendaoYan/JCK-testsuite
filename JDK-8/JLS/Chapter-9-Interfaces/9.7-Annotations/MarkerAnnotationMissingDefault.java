/*
 * @test
 * @summary JLS 9.7.2 (Java SE 8): the marker annotation form is legal only if
 *          all elements of the annotation type have default values; omitting
 *          the element-value list when an element has no default is a
 *          compile-time error.
 * @compile/fail/ref=MarkerAnnotationMissingDefault.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MarkerAnnotationMissingDefault.java
 */

@interface MarkerMissingDefaultA { int x(); }

@MarkerMissingDefaultA
class MarkerAnnotationMissingDefault {}   // error: x has no default value
