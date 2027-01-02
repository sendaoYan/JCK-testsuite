/*
 * @test
 * @summary JLS 4.10.3: for reference types S >1 T implies S[] >1 T[], so
 *          Number[] is a supertype of Integer[].
 * @run main BoxedArraySubtyping
 */

public class BoxedArraySubtyping {
    public static void main(String[] args) {
        Number[] na = new Integer[0];
        if (!(na instanceof Integer[])) throw new AssertionError("Integer[] <: Number[]");
        na = new Double[2];
        if (na.length != 2) throw new AssertionError("Double[] <: Number[]");
        System.out.println("PASS");
    }
}
