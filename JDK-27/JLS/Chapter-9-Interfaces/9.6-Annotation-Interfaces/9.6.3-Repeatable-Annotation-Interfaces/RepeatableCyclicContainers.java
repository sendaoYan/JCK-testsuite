/*
 * @test
 * @summary JLS 9.6.3: two annotation interfaces cannot specify each other as
 *          their containing annotation interface, because that requires each
 *          to declare an element of the other's type, which is a cyclic
 *          annotation element declaration.
 * @compile/fail/ref=RepeatableCyclicContainers.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RepeatableCyclicContainers.java
 */

import java.lang.annotation.Repeatable;

@Repeatable(B.class)
@interface A {
    B[] value();
}

@Repeatable(A.class)
@interface B {
    A[] value();
}
