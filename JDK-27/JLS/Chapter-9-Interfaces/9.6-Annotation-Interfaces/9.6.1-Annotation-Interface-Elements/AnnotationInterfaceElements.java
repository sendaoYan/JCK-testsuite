/*
 * @test
 * @summary JLS 9.6.1: an annotation interface element's return type must be a
 *          primitive, String, Class, an enum type, an annotation interface type,
 *          or an array of one of these.
 * @run main AnnotationInterfaceElements
 */

public class AnnotationInterfaceElements {
    enum Level { BAD, INDIFFERENT, GOOD }

    @interface Name {
        String first();
        String last();
    }

    @interface Meta {
        int count();        // primitive
        String label();     // String
        Class<?> type();    // Class
        Level level();      // enum type
        Name name();        // annotation interface type
        String[] tags();    // array type
    }

    static void checkReturnType(Class<?> iface, String name, Class<?> expected)
            throws Exception {
        Class<?> actual = iface.getDeclaredMethod(name).getReturnType();
        if (actual != expected)
            throw new AssertionError(name + " return type: " + actual + " != " + expected);
    }

    public static void main(String[] args) throws Exception {
        if (Meta.class.getDeclaredMethods().length != 6)
            throw new AssertionError("element count: " + Meta.class.getDeclaredMethods().length);
        checkReturnType(Meta.class, "count", int.class);
        checkReturnType(Meta.class, "label", String.class);
        checkReturnType(Meta.class, "type", Class.class);
        checkReturnType(Meta.class, "level", Level.class);
        checkReturnType(Meta.class, "name", Name.class);
        checkReturnType(Meta.class, "tags", String[].class);
        checkReturnType(Name.class, "first", String.class);
        checkReturnType(Name.class, "last", String.class);
        System.out.println("PASS");
    }
}
