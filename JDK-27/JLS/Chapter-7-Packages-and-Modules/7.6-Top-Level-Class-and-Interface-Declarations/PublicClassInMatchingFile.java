/*
 * @test
 * @summary JLS 7.6: a public top level class is declared in a file whose name
 *          matches the class name; it compiles and its modifier is public.
 * @run main PublicClassInMatchingFile
 */

public class PublicClassInMatchingFile {
    public static void main(String[] args) {
        if (!java.lang.reflect.Modifier.isPublic(PublicClassInMatchingFile.class.getModifiers()))
            throw new AssertionError("not public");

        System.out.println("PASS");
    }
}
