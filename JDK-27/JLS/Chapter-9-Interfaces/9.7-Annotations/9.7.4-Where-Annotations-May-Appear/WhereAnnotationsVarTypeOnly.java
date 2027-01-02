/*
 * @test
 * @summary JLS 9.7.4: if an annotation appears before a variable declaration
 *          that uses var and its interface is applicable only in type contexts,
 *          there is no closest type and a compile-time error occurs.
 * @compile/fail/ref=WhereAnnotationsVarTypeOnly.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WhereAnnotationsVarTypeOnly.java
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

@Target(ElementType.TYPE_USE)
@interface Foo {}

class WhereAnnotationsVarTypeOnly {
    void m() {
        @Foo var x = 1;
    }
}
