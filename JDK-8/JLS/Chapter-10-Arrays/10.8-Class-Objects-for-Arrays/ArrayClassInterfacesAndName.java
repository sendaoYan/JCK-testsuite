/*
 * @test
 * @summary JLS 10.8 (Java SE 8, Example 10.8-1): the Class object of every array
 *          acts as if the direct superclass is Object and it implements
 *          Cloneable and java.io.Serializable, in that order; String[].class
 *          has the binary name [Ljava.lang.String;.
 * @run main ArrayClassInterfacesAndName
 */

public class ArrayClassInterfacesAndName {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        Class<?>[] ifs = int[].class.getInterfaces();
        check(ifs.length == 2, "int[] implements exactly two interfaces");
        check(ifs[0] == Cloneable.class, "first interface is Cloneable");
        check(ifs[1] == java.io.Serializable.class, "second interface is java.io.Serializable");

        Class<?>[] ifs2 = String[][].class.getInterfaces();
        check(ifs2.length == 2 && ifs2[0] == Cloneable.class && ifs2[1] == java.io.Serializable.class,
              "String[][] has the same direct interfaces in the same order");

        check(String[].class.getName().equals("[Ljava.lang.String;"),
              "String[].class.getName(): " + String[].class.getName());
        check(int[].class.getName().equals("[I"), "int[].class.getName(): " + int[].class.getName());
        check(int[][].class.getName().equals("[[I"), "int[][].class.getName(): " + int[][].class.getName());
        System.out.println("PASS (" + passed + " assertions)");
    }
}
