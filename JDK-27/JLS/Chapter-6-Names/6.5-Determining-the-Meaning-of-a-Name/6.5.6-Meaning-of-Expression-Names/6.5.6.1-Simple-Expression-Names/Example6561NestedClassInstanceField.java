/*
 * @test
 * @summary JLS 6.5.6.1 Example 6.5.6.1-2: an instance variable of class Test may
 *          not be referenced in the declaration of a nested class Matcher that
 *          is not an inner class of Test (here Matcher is nested in a local
 *          interface, which is implicitly static).
 * @compile/fail/ref=Example6561NestedClassInstanceField.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US Example6561NestedClassInstanceField.java
 */

class Example6561NestedClassInstanceField {
    static String a;
    String b;

    int index() {
        interface I {
            class Matcher {
                void check() {
                    if (a == null || b == null) {   // error: b from static context
                        throw new IllegalArgumentException();
                    }
                }
            }
        }
        I.Matcher matcher = new I.Matcher();
        matcher.check();
        return 0;
    }
}
