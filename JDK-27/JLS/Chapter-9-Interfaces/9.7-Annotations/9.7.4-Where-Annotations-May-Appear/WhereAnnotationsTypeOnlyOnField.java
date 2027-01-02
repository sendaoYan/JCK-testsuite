/*
 * @test
 * @summary JLS 9.7.4: it is a compile-time error if an annotation of interface
 *          A applies to the outermost level of a type in a type context and A
 *          is not applicable in type contexts or the declaration context which
 *          occupies the same syntactic location.
 * @compile/fail/ref=WhereAnnotationsTypeOnlyOnField.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WhereAnnotationsTypeOnlyOnField.java
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@interface T {}

class WhereAnnotationsTypeOnlyOnField {
    @T int f;
}
