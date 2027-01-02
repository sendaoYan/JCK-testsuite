/*
 * @test
 * @summary JLS 14.30.1: it is a compile-time error if the ReferenceType (or any
 *          part of it) of a record pattern is annotated.
 * @compile/fail/ref=RecordPatternAnnotatedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordPatternAnnotatedFail.java
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

class RecordPatternAnnotatedFail {
    @Target(ElementType.TYPE_USE)
    @interface A { }

    record R(int a) { }

    void m(Object o) {
        if (o instanceof @A R(var x)) { }
    }
}
