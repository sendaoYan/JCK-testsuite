/*
 * @test
 * @summary JLS 8.1.1.2: an enum class (implicitly final or implicitly sealed) and
 *          a record class (implicitly final) can implement a sealed interface
 *          without declaring final, sealed, or non-sealed.
 * @run main EnumRecordImplementSealedInterface
 */
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

sealed interface Color permits Hue, Rgb {}

enum Hue implements Color { RED, GREEN }

record Rgb(int r, int g, int b) implements Color {}

public class EnumRecordImplementSealedInterface {
    public static void main(String[] args) {
        Color h = Hue.RED;
        Color r = new Rgb(1, 2, 3);
        if (!(h instanceof Hue) || !(r instanceof Rgb))
            throw new AssertionError("enum/record implement sealed interface");
        if (!Color.class.isSealed()) throw new AssertionError("Color must be sealed");
        Class<?>[] permitted = Color.class.getPermittedSubclasses();
        if (permitted == null) throw new AssertionError("permitted subclasses");
        Set<Class<?>> set = new HashSet<>(Arrays.asList(permitted));
        if (set.size() != 2 || !set.contains(Hue.class) || !set.contains(Rgb.class))
            throw new AssertionError("permitted subclasses = " + set);
        System.out.println("PASS");
    }
}
