/*
 * @test
 * @summary JLS 9.7.4 (Java SE 8): a type annotation on a package name component
 *          is inadmissible; annotating lang in java.lang.Object cannot resolve
 *          lang as a type.
 * @compile/fail/ref=AnnotationTypeOnMiddlePackageName.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationTypeOnMiddlePackageName.java
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

@Target(ElementType.TYPE_USE)
@interface ScopeTB {}

class AnnotationTypeOnMiddlePackageName {
    java.@ScopeTB lang.Object g;   // error: lang is a package name, not a class
}
