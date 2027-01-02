/*
 * @test
 * @summary JLS 9.3: if an interface declares a field with a certain name, that
 *          declaration hides any accessible declaration of a field with the
 *          same name in superinterfaces of the interface.
 * @run main InterfaceFieldHidesSuperinterfaceField
 */

interface SuperField {
    int X = 1;
}

interface SubField extends SuperField {
    int X = 2;
}

public class InterfaceFieldHidesSuperinterfaceField {
    public static void main(String[] args) {
        if (SuperField.X != 1)
            throw new AssertionError("SuperField.X: " + SuperField.X);
        if (SubField.X != 2)
            throw new AssertionError("SubField.X: " + SubField.X);
        System.out.println("PASS");
    }
}
