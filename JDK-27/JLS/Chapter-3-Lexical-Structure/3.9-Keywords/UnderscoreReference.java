/*
 * @test
 * @summary JLS 6.1: an entity declared using the keyword _ cannot be referred
 *          to by name; a reference to _ is a compile-time error.
 * @compile/fail/ref=UnderscoreReference.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnderscoreReference.java
 */
public class UnderscoreReference {
    public static void main(String[] args) {
        int _ = 1;
        System.out.println(_);
    }
}
