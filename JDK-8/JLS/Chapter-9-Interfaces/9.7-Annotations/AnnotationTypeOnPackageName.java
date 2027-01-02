/*
 * @test
 * @summary JLS 9.7.4 (Java SE 8): a type annotation is inadmissible if the simple
 *          name closest to it is classified as a PackageName, not a TypeName;
 *          an annotation TA on java.lang.Object is illegal because it is closest
 *          to package java.
 * @compile/fail/ref=AnnotationTypeOnPackageName.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationTypeOnPackageName.java
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

@Target(ElementType.TYPE_USE)
@interface ScopeTA {}

class AnnotationTypeOnPackageName {
    @ScopeTA java.lang.Object f;   // error: cannot annotate package name java
}
