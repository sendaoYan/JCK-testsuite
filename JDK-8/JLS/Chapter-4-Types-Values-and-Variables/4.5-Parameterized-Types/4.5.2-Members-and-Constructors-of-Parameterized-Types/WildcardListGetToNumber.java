/*
 * @test
 * @summary JLS 4.5.2 (Java SE 8): in List<?>, get() returns the captured type
 *          CAP#1 whose upper bound is Object, not Number; assigning it to
 *          Number is a compile-time error.
 * @compile/fail/ref=WildcardListGetToNumber.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WildcardListGetToNumber.java
 */

import java.util.List;

class WildcardListGetToNumber {
    void m(List<?> l) {
        Number n = l.get(0);
    }
}
