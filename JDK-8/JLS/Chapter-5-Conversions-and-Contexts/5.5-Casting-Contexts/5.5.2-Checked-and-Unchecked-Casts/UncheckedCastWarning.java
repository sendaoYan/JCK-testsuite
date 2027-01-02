/*
 * @test
 * @summary JLS 5.5.2 (Java SE 8): an unchecked cast - to a parameterized type
 *          (partially or completely unchecked) or to a type variable - causes
 *          a compile-time unchecked warning, which is an error with -Werror.
 * @compile/fail/ref=UncheckedCastWarning.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US -Xlint:unchecked -Werror UncheckedCastWarning.java
 */

import java.util.List;

class UncheckedCastWarning {
    <T> T typeVarCast(Object o) {
        return (T) o;                         // unchecked cast to a type variable
    }

    void casts(Object o, List raw) {
        List<String> partial = (List<String>) o;      // partially unchecked cast
        List<String> complete = (List<String>) raw;   // completely unchecked cast
    }
}
