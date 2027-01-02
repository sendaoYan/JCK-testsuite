/*
 * @test
 * @summary JLS 8.10.3: the implicitly declared equals method compares primitive
 *          components as if by the wrapper class compare method (so NaN equals
 *          NaN and -0.0 differs from 0.0), and hashCode is consistent with it.
 * @run main RecordFloatComponentEquals
 */

public record RecordFloatComponentEquals(float f, double d) {
    public static void main(String[] args) {
        if (!new RecordFloatComponentEquals(Float.NaN, 1.0).equals(
                new RecordFloatComponentEquals(Float.NaN, 1.0)))
            throw new AssertionError("Float NaN equals Float NaN");
        if (!new RecordFloatComponentEquals(1.0f, Double.NaN).equals(
                new RecordFloatComponentEquals(1.0f, Double.NaN)))
            throw new AssertionError("Double NaN equals Double NaN");
        if (new RecordFloatComponentEquals(0.0f, 1.0).equals(
                new RecordFloatComponentEquals(-0.0f, 1.0)))
            throw new AssertionError("0.0f must differ from -0.0f");
        if (new RecordFloatComponentEquals(1.0f, 0.0).equals(
                new RecordFloatComponentEquals(1.0f, -0.0)))
            throw new AssertionError("0.0 must differ from -0.0");
        if (new RecordFloatComponentEquals(Float.NaN, 1.0).hashCode() !=
                new RecordFloatComponentEquals(Float.NaN, 1.0).hashCode())
            throw new AssertionError("NaN hashCode consistency");
        if (new RecordFloatComponentEquals(0.0f, 1.0).hashCode() ==
                new RecordFloatComponentEquals(-0.0f, 1.0).hashCode())
            throw new AssertionError("0.0f and -0.0f hash codes differ");
        System.out.println("PASS");
    }
}
