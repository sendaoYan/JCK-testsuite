/*
 * @test
 * @summary JLS 10.9: an array of char is not a String; neither a char[] can be
 *          assigned to a String nor a String to a char[] (compile-time
 *          incompatible types).
 * @compile/fail/ref=CharArrayStringIncompatible.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CharArrayStringIncompatible.java
 */
class CharArrayStringIncompatible {
    void m() {
        String s = new char[] { 'a' };   // error: incompatible types
        char[] c = "abc";                // error: incompatible types
    }
}
