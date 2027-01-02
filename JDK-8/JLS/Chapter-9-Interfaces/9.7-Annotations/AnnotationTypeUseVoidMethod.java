/*
 * @test
 * @summary JLS 9.7.4 (Java SE 8): if a TYPE_USE-only annotation appears before a
 *          void method declaration, it is deemed to apply only to the closest
 *          type, but a void method has no type there, so a compile-time error
 *          occurs.
 * @compile/fail/ref=AnnotationTypeUseVoidMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationTypeUseVoidMethod.java
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

@Target(ElementType.TYPE_USE)
@interface TypeUseTA {}

class AnnotationTypeUseVoidMethod {
    @TypeUseTA void m() {}   // error: annotation type not applicable
}
