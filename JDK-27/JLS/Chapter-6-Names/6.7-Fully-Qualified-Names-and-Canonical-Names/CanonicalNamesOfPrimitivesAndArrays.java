/*
 * @test
 * @summary JLS 6.7: canonical names of primitive types are their keywords;
 *          canonical names of array types append [] to the component type's
 *          canonical name; top level classes in a named package have their
 *          fully qualified name as canonical name; a top level class in an
 *          unnamed package has its simple name as canonical name; a named
 *          package's fully qualified name is its dotted name.
 * @run main CanonicalNamesOfPrimitivesAndArrays
 */

public class CanonicalNamesOfPrimitivesAndArrays {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    @SuppressWarnings("deprecation")
    public static void main(String[] args) {
        check(long.class.getCanonicalName().equals("long"), "long");
        check(boolean.class.getCanonicalName().equals("boolean"), "boolean");
        check(double[].class.getCanonicalName().equals("double[]"), "double[]");
        check(String[][][][].class.getCanonicalName().equals("java.lang.String[][][][]"),
              "String[][][][]");
        check(Object.class.getCanonicalName().equals("java.lang.Object"), "Object");
        check(java.lang.Package.getPackage("java.lang").getName().equals("java.lang"),
              "package java.lang");
        check(CanonicalNamesOfPrimitivesAndArrays.class.getCanonicalName()
                  .equals("CanonicalNamesOfPrimitivesAndArrays"),
              "top level class in unnamed package");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
