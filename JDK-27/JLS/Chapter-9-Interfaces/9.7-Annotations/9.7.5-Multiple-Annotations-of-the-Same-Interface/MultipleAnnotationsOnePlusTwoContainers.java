/*
 * @test
 * @summary JLS 9.7.5: it is a compile-time error if, in a declaration context,
 *          there is one annotation of a repeatable annotation interface A and
 *          multiple annotations of the containing annotation interface of A.
 * @compile/fail/ref=MultipleAnnotationsOnePlusTwoContainers.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MultipleAnnotationsOnePlusTwoContainers.java
 */

import java.lang.annotation.Repeatable;

@Repeatable(C.class)
@interface A {
    int v();
}

@interface C {
    A[] value();
}

@A(v = 1) @C({@A(v = 2)}) @C({@A(v = 3)})
class MultipleAnnotationsOnePlusTwoContainers {}
