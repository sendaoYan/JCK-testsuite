/*
 * @test
 * @summary JLS 4.5.2 (Java SE 8): in List<String>, get() has type String, so
 *          assigning its result to Integer is a compile-time error.
 * @compile/fail/ref=StringListGetToInteger.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StringListGetToInteger.java
 */

import java.util.List;

class StringListGetToInteger {
    void m(List<String> ls) {
        Integer i = ls.get(0);
    }
}
