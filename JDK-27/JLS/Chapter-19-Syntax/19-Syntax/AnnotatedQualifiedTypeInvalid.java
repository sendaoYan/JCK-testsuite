/*
 * @test
 * @summary JLS 19 (ClassType): a type annotation may not appear between the
 *          identifiers of a PackageName in a qualified class type; only after
 *          the last dot before TypeIdentifier is it admissible.
 * @compile/fail/ref=AnnotatedQualifiedTypeInvalid.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotatedQualifiedTypeInvalid.java
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

class AnnotatedQualifiedTypeInvalid {
    @Target(ElementType.TYPE_USE) @Retention(RetentionPolicy.RUNTIME) @interface A {}

    java.@A util.List<String> f;
}
