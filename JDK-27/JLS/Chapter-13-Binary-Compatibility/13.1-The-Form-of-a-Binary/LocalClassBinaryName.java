/*
 * @test
 * @summary JLS 13.1: the binary name of a local class or interface consists of the
 *          binary name of its immediately enclosing class or interface, followed
 *          by $, followed by a non-empty sequence of digits, followed by the
 *          simple name of the local class or interface.
 * @run main LocalClassBinaryName
 */

public class LocalClassBinaryName {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        String localClass = localClassName();
        check(localClass.matches("LocalClassBinaryName\\$\\d+Local"),
                "local class binary name is Outer$<digits>Local: " + localClass);

        String localIface = localInterfaceName();
        check(localIface.matches("LocalClassBinaryName\\$\\d+LocalIface"),
                "local interface binary name is Outer$<digits>LocalIface: " + localIface);
        System.out.println("PASS (" + passed + " assertions)");
    }

    static String localClassName() {
        class Local { }
        return Local.class.getName();
    }

    static String localInterfaceName() {
        interface LocalIface { }
        return LocalIface.class.getName();
    }
}
