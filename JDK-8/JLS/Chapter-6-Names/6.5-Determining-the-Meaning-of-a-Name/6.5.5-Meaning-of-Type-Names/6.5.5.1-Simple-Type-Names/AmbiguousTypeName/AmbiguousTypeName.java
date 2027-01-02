/*
 * @test
 * @summary JLS 6.5.5.1 (Java SE 8): it is a compile-time error if a simple type
 *          name is in the scope of more than one visible declaration of a type
 *          with that name (here two type-import-on-demand declarations).
 * @compile amb1/T.java amb2/T.java
 * @compile/fail/ref=AmbiguousTypeName.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AmbiguousTypeName.java
 */

import amb1.*;
import amb2.*;

class AmbiguousTypeName {
    T t;   // error: reference to T is ambiguous
}
