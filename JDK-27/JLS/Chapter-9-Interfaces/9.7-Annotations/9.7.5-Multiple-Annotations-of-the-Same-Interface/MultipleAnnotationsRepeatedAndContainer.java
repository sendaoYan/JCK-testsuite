/*
 * @test
 * @summary JLS 9.7.5: it is a compile-time error if, in a declaration context,
 *          there are multiple annotations of a repeatable annotation interface
 *          A and any annotations of the containing annotation interface of A.
 * @compile/fail/ref=MultipleAnnotationsRepeatedAndContainer.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MultipleAnnotationsRepeatedAndContainer.java
 */

import java.lang.annotation.Repeatable;

@Repeatable(C.class)
@interface A {
    int v();
}

@interface C {
    A[] value();
}

@A(v = 0) @A(v = 1) @C({@A(v = 2)})
class MultipleAnnotationsRepeatedAndContainer {}
