/*
 * @test
 * @summary JLS 8.9.2: a constructor in an enum declaration may refer to a
 *          static field of the enum class if the field is a constant variable.
 * @run main EnumConstructorConstantVariableAllowed
 */

public class EnumConstructorConstantVariableAllowed {
    enum E {
        A(1), B(2);
        static final int FACTOR = 10;   // constant variable
        final int value;
        E(int v) { value = v * FACTOR; }
    }

    public static void main(String[] args) {
        if (E.A.value != 10) throw new AssertionError("A.value");
        if (E.B.value != 20) throw new AssertionError("B.value");
        System.out.println("PASS");
    }
}
