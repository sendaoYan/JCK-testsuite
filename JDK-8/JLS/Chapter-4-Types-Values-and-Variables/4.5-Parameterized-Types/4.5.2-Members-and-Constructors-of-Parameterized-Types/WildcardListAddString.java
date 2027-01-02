/*
 * @test
 * @summary JLS 4.5.2 (Java SE 8): the type of add in List<?> is the captured
 *          type CAP#1, which is not a supertype of String; l.add("x") is a
 *          compile-time error (only null may be added).
 * @compile/fail/ref=WildcardListAddString.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WildcardListAddString.java
 */

import java.util.List;

class WildcardListAddString {
    void m(List<?> l) {
        l.add("x");
    }
}
