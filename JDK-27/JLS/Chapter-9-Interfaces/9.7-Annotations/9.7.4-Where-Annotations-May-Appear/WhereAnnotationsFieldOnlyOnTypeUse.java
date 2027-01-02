/*
 * @test
 * @summary JLS 9.7.4: it is a compile-time error if an annotation of interface
 *          A applies to a part of a type (not the outermost level) in a type
 *          context and A is not applicable in type contexts.
 * @compile/fail/ref=WhereAnnotationsFieldOnlyOnTypeUse.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WhereAnnotationsFieldOnlyOnTypeUse.java
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

@Target(ElementType.FIELD)
@interface F {}

class WhereAnnotationsFieldOnlyOnTypeUse {
    java.util.List<@F String> x;
}
