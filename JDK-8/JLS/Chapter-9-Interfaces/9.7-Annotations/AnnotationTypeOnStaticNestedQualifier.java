/*
 * @test
 * @summary JLS 9.7.4 (Java SE 8): a type annotation is inadmissible on a simple
 *          name followed by "." and another TypeName when that name does not
 *          denote an inner class; annotating A in A.B is illegal because B is
 *          static and A.this is not legal.
 * @compile/fail/ref=AnnotationTypeOnStaticNestedQualifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationTypeOnStaticNestedQualifier.java
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

@Target(ElementType.TYPE_USE)
@interface ScopeTC {}

class AnnotationTypeOnStaticNestedQualifier {
    static class A {
        static class B {}
    }
    @ScopeTC A.B x;   // error: A is not an inner class qualifier
}
