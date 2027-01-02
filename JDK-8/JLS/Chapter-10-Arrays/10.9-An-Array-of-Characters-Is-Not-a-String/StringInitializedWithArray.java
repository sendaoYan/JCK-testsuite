/*
 * @test
 * @summary JLS 10.9 (Java SE 8): an array of char is not a String; a String
 *          variable cannot be initialized with an array initializer.
 * @compile/fail/ref=StringInitializedWithArray.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StringInitializedWithArray.java
 */

class StringInitializedWithArray {
    void m() {
        String s = { "a" };   // error: illegal initializer for String
    }
}
