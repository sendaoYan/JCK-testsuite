/*
 * @test
 * @summary JLS 9.1.3: if circularly declared interfaces are detected at run
 *          time as interfaces are loaded, a ClassCircularityError is thrown.
 * @compile CircularInterfaceA.jasm CircularInterfaceB.jasm
 * @run main CircularInterfaceRuntime
 */

public class CircularInterfaceRuntime {
    public static void main(String[] args) {
        boolean threw = false;
        try {
            Class.forName("CircularInterfaceA");
        } catch (ClassCircularityError e) {
            threw = true;
        } catch (ClassNotFoundException e) {
            throw new AssertionError("class files missing", e);
        }
        if (!threw)
            throw new AssertionError("expected ClassCircularityError");
        System.out.println("PASS");
    }
}
