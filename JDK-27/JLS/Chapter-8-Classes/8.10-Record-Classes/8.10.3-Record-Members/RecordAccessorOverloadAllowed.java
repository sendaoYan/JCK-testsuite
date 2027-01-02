/*
 * @test
 * @summary JLS 8.10.3: a method with the component's name but formal parameters
 *          is not an accessor method; it is a legal overload, and the implicit
 *          accessor method with no parameters is still declared.
 * @run main RecordAccessorOverloadAllowed
 */

public record RecordAccessorOverloadAllowed(int x) {
    public int x(int delta) { return x + delta; }   // overload, not an accessor

    public static void main(String[] args) {
        RecordAccessorOverloadAllowed r = new RecordAccessorOverloadAllowed(5);
        if (r.x() != 5) throw new AssertionError("implicit accessor");
        if (r.x(1) != 6) throw new AssertionError("overloaded method");
        System.out.println("PASS");
    }
}
