/*
 * @test
 * @summary JLS 4.1: the null type has no name, so it is impossible to cast to
 *          it. Note: javac rejects a cast to the null type during parsing, so
 *          the baseline records parser diagnostics.
 * @compile/fail/ref=NullTypeCast.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NullTypeCast.java
 */

public class NullTypeCast {
    void m(Object o) {
        Object o2 = (null) o;
    }
}
