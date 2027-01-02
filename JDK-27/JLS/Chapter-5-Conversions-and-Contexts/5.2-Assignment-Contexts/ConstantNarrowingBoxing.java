/*
 * @test
 * @summary JLS 5.2: a constant expression of type int may be narrowed and then
 *          boxed when the variable is of type Byte, Short, or Character and the
 *          value is representable in byte, short, or char respectively.
 * @run main ConstantNarrowingBoxing
 */

public class ConstantNarrowingBoxing {
    public static void main(String[] args) {
        Byte b = 42;
        Short s = 42;
        Character c = 65;

        if (b.byteValue() != 42) throw new AssertionError("Byte narrowing + boxing");
        if (s.shortValue() != 42) throw new AssertionError("Short narrowing + boxing");
        if (c.charValue() != 'A') throw new AssertionError("Character narrowing + boxing");

        System.out.println("PASS");
    }
}
