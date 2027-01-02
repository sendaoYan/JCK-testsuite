/*
 * @test
 * @summary JLS 14.11.1: in a switch block of statement groups, a statement
 *          group may not fall through into a case label that declares pattern
 *          variables.
 * @compile/fail/ref=PatternFallThroughFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PatternFallThroughFail.java
 */

class PatternFallThroughFail {
    void m(Object o) {
        switch (o) {
            case String s:
                System.out.println(s);
            case Integer i:
                System.out.println(i);
            default:
        }
    }
}
