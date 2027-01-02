/*
 * @test
 * @summary JLS 9.6.4.1 (Java SE 8): an annotation type whose Target names only
 *          ElementType.METHOD is not applicable to field declarations.
 * @compile/fail/ref=TargetMethodAnnotationOnField.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TargetMethodAnnotationOnField.java
 */

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@interface M {}
class C {
    @M int f;   // error: annotation type not applicable to this kind of declaration
}
