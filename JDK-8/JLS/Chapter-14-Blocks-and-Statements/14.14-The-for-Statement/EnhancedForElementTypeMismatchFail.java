/*
 * @test
 * @summary JLS 14.14.2 (Java SE 8): the element type of the enhanced for
 *          statement's declared variable must be assignable from the element
 *          type of the iterated array or Iterable; iterating List<String> with
 *          an int loop variable is a compile-time error.
 * @compile/fail/ref=EnhancedForElementTypeMismatchFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnhancedForElementTypeMismatchFail.java
 */

import java.util.List;

class EnhancedForElementTypeMismatchFail {
    void m(List<String> l) {
        for (int i : l) {   // error: String cannot be converted to int
        }
    }
}
