/*
 * @test
 * @summary JLS 8.4.8.3: an overriding method may declare checked exceptions that
 *          are the same class or subclasses of those declared by the overridden
 *          method.
 * @run main OverrideThrowsCheckedSubtype
 */
import java.io.FileNotFoundException;
import java.io.IOException;

class ThrowsBase {
    void m() throws IOException {}
}

class OverrideThrowsCheckedSubtype extends ThrowsBase {
    @Override void m() throws FileNotFoundException {}

    public static void main(String[] args) {
        ThrowsBase b = new OverrideThrowsCheckedSubtype();
        try {
            b.m();
        } catch (IOException e) {
            throw new AssertionError("unexpected: " + e);
        }
        try {
            ThrowsBase.class.getDeclaredMethod("m");
            OverrideThrowsCheckedSubtype.class.getDeclaredMethod("m");
        } catch (NoSuchMethodException e) {
            throw new AssertionError(e);
        }
        System.out.println("PASS");
    }
}
