/*
 * @test
 * @summary JLS 5.1.6.2 (Java SE 27): an unchecked narrowing reference conversion
 *          causes a compile-time unchecked warning unless suppressed.
 *          Converting raw Collection to ArrayList<String> is partially
 *          unchecked and must produce unchecked.cast.to.type.
 * @compile/fail/ref=UncheckedCastWarning.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US -Xlint:unchecked -Werror UncheckedCastWarning.java
 */

import java.util.Collection;
import java.util.ArrayList;

class UncheckedCastWarning {
    static ArrayList<String> downcast(Collection raw) {
        return (ArrayList<String>) raw;   // unchecked warning: cast to ArrayList<String>
    }
}
