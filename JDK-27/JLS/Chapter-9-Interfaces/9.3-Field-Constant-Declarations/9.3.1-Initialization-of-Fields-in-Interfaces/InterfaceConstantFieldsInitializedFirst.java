/*
 * @test
 * @summary JLS 9.3.1: interface fields that are constant variables are
 *          initialized before other interface fields, so a constant field is
 *          never observed with its default initial value even while another
 *          field initializer is running during interface initialization.
 * @run main InterfaceConstantFieldsInitializedFirst
 */

public class InterfaceConstantFieldsInitializedFirst {
    static int observedConstant = -1;

    static int probe() {
        try {
            observedConstant = (Integer) Target.class
                    .getDeclaredField("CONST").get(null);
        } catch (ReflectiveOperationException e) {
            throw new Error(e);
        }
        return observedConstant;
    }

    interface Target {
        int NONCONST = probe();   // runs during interface initialization
        int CONST = 42;           // constant variable, initialized first
    }

    public static void main(String[] args) {
        int nonConst = Target.NONCONST;
        if (observedConstant != 42)
            throw new AssertionError("constant field observed as "
                    + observedConstant + " during initialization");
        if (nonConst != 42)
            throw new AssertionError("NONCONST: " + nonConst);
        if (Target.CONST != 42)
            throw new AssertionError("CONST: " + Target.CONST);
        System.out.println("PASS");
    }
}
