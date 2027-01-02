/*
 * @test
 * @summary JLS 9.7.4: a type annotation is admissible on an enclosing type
 *          name when that type has a lexically enclosing instance; annotating C in
 *          the type C.D is legal because C.this is legal inside D.
 * @compile WhereAnnotationsNonStaticNestedQualifier.java
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

@Target(ElementType.TYPE_USE)
@interface Foo {}

class C {
    class D {}
}

class WhereAnnotationsNonStaticNestedQualifier {
    @Foo C.D x;
}
