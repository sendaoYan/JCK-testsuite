/*
 * @test
 * @summary JLS 10.9 (Java SE 8): an array of char is not a String; a char[]
 *          variable cannot be initialized from a String.
 * @compile/fail/ref=CharArrayInitializedWithString.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CharArrayInitializedWithString.java
 */

class CharArrayInitializedWithString {
    void m() {
        char[] c = "ab";   // error: incompatible types
    }
}
