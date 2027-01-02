/*
 * @test
 * @summary JLS 9.7.3 (Java SE 8): the single-element annotation form is legal
 *          for an annotation type with multiple elements only if one element is
 *          named value and all others have defaults; an annotation type without
 *          a value element rejects the single-element form with argument 5.
 * @compile/fail/ref=SingleElementAnnotationNoValueElement.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SingleElementAnnotationNoValueElement.java
 */

@interface SingleElemNoValueA { int x(); int y() default 1; }

@SingleElemNoValueA(5)   // error: no element named value; x missing default
class SingleElementAnnotationNoValueElement {}
