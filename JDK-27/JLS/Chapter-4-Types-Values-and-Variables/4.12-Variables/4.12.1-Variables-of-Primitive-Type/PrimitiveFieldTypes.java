/*
 * @test
 * @summary JLS 4.12.1: a variable of a primitive type holds a value of that
 *          exact primitive type; the declared field types are the exact
 *          primitive types.
 * @run main PrimitiveFieldTypes
 */

public class PrimitiveFieldTypes {
    byte b;
    short s;
    int i;
    long l;
    char c;
    float f;
    double d;
    boolean z;

    public static void main(String[] args) throws Exception {
        check("b", byte.class);
        check("s", short.class);
        check("i", int.class);
        check("l", long.class);
        check("c", char.class);
        check("f", float.class);
        check("d", double.class);
        check("z", boolean.class);
        System.out.println("PASS");
    }

    static void check(String name, Class<?> expected) throws Exception {
        Class<?> actual = PrimitiveFieldTypes.class.getDeclaredField(name).getType();
        if (actual != expected) {
            throw new AssertionError(name + " must have type " + expected + ", got " + actual);
        }
    }
}
