/*
 * @test
 * @summary JLS 9.1.2 (Java SE 8): parameterized types that use the same
 *          generic interface with different type arguments share the same
 *          interface at run time (erasure); the type arguments are available
 *          only as generic signature metadata.
 * @run main GenericInterfaceSameRuntimeClass
 */

import java.lang.reflect.ParameterizedType;

public class GenericInterfaceSameRuntimeClass {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface Box<T> {
        T get();
    }

    static class StringBox implements Box<String> {
        public String get() { return "hello"; }
    }

    static class IntegerBox implements Box<Integer> {
        public Integer get() { return 42; }
    }

    public static void main(String[] args) {
        Class<?> fromString = StringBox.class.getInterfaces()[0];
        Class<?> fromInteger = IntegerBox.class.getInterfaces()[0];
        check(fromString == Box.class, "StringBox implements Box.class at run time");
        check(fromInteger == Box.class, "IntegerBox implements Box.class at run time");
        check(fromString == fromInteger, "parameterized interface is the same Class object");
        check(Box.class.getTypeParameters().length == 1, "Box has one type parameter");

        ParameterizedType pt1 = (ParameterizedType) StringBox.class.getGenericInterfaces()[0];
        ParameterizedType pt2 = (ParameterizedType) IntegerBox.class.getGenericInterfaces()[0];
        check(pt1.getRawType() == Box.class && pt1.getActualTypeArguments()[0] == String.class,
              "StringBox generic signature carries String");
        check(pt2.getRawType() == Box.class && pt2.getActualTypeArguments()[0] == Integer.class,
              "IntegerBox generic signature carries Integer");

        Box<String> bs = new StringBox();
        Box<Integer> bi = new IntegerBox();
        check(bs.get().equals("hello") && bi.get() == 42, "parameterized dispatch");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
