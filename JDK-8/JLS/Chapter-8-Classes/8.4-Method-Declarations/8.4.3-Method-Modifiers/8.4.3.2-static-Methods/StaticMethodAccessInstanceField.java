/*
 * @test
 * @summary JLS 8.4.3.2 (Java SE 8): unqualified references to instance variables from a
 *          static context are disallowed.
 * @compile/fail/ref=StaticMethodAccessInstanceField.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticMethodAccessInstanceField.java
 */

class StaticMethodAccessInstanceField {
    int x;
    static void m() {
        x = 5;   // error: non-static variable x cannot be referenced
    }
}
