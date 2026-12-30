/*
 * @test
 * @summary JLS 6.5.5.1 (Java SE 27): it is a compile-time error if a simple type
 *          name is in the scope of more than one visible declaration of a type
 *          with that name (here two single-type imports).
 * @compile amb1/T.java amb2/T.java
 * @compile/fail/ref=AmbiguousTypeName.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AmbiguousTypeName.java
 */

import amb1.T;
import amb2.T;   // error: T is already defined in this compilation unit

class AmbiguousTypeName {
    T t;
}
