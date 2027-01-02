/*
 * @test
 * @summary JLS 9.6.3 (Java SE 8): a containing annotation type TC of T must
 *          declare a value() method whose return type is T[]; returning an
 *          array of another annotation type is a compile-time error.
 * @compile/fail/ref=RepeatableValueReturnNotArrayOfT.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RepeatableValueReturnNotArrayOfT.java
 */

import java.lang.annotation.Repeatable;

@interface Other {}
@interface Foos {
    Other[] value();
}
@Repeatable(Foos.class)
@interface Foo {}   // error: Foos is not a containing annotation type of Foo
