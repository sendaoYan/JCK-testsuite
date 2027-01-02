/*
 * @test
 * @summary JLS 9.7.4: a type annotation is not admissible if the simple name to
 *          which the annotation is closest is classified as a PackageName, not
 *          a TypeName; annotating java in java.lang.Object is illegal.
 * @compile/fail/ref=WhereAnnotationsPackageName.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WhereAnnotationsPackageName.java
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

@Target(ElementType.TYPE_USE)
@interface TA {}

class WhereAnnotationsPackageName {
    @TA java.lang.Object f;
}
