/*
 * @test
 * @summary JLS 10.5 / 5.1.9: one may declare a variable of an array type whose
 *          element type is non-reifiable, but assigning the result of an array
 *          creation expression to it (here via a cast to List<String>[]) is
 *          necessarily an unchecked conversion and produces a compile-time
 *          unchecked warning.
 * @compile/fail/ref=UncheckedCastToGenericArray.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US -Xlint:unchecked -Werror UncheckedCastToGenericArray.java
 */
import java.util.List;

class UncheckedCastToGenericArray {
    void m() {
        List<String>[] b = (List<String>[]) new List<?>[1];   // unchecked warning
    }
}
