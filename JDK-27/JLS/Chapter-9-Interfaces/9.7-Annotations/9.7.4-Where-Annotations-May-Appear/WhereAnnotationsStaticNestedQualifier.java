/*
 * @test
 * @summary JLS 9.7.4: a type annotation is not admissible if the annotated
 *          simple name is followed by "." and another TypeName that denotes a
 *          static nested class; annotating A in the type A.B is illegal because
 *          A.this is not legal.
 * @compile/fail/ref=WhereAnnotationsStaticNestedQualifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WhereAnnotationsStaticNestedQualifier.java
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

@Target(ElementType.TYPE_USE)
@interface Foo {}

class A {
    static class B {}
}

class WhereAnnotationsStaticNestedQualifier {
    @Foo A.B x;
}
