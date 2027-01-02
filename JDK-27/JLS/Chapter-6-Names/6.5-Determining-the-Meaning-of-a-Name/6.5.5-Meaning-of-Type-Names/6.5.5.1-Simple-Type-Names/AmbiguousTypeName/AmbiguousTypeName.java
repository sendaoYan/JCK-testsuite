/*
 * @test
 * @summary JLS 6.5.5.1 (Java SE 27): a simple type name must be in the scope of
 *          exactly one declaration of a type with that name; here two
 *          type-import-on-demand declarations make T ambiguous.
 * @compile amb1/T.java amb2/T.java
 * @compile/fail/ref=AmbiguousTypeName.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AmbiguousTypeName.java
 */

import amb1.*;
import amb2.*;

class AmbiguousTypeName {
    T t;
}
