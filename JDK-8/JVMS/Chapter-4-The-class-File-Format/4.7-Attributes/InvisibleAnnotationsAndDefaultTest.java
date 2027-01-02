/*
 * @test
 * @summary JVMS 4.7.17/4.7.16.1/4.7.22: RuntimeInvisibleAnnotations and
 *          RuntimeInvisibleParameterAnnotations (CLASS retention) are present
 *          in the class file but must not be returned by reflective APIs; an
 *          annotation type's AnnotationDefault values for every element_value
 *          tag (B/C/D/F/J/S/Z/s/e/c/@/[) are returned by getDefaultValue().
 * @run main InvisibleAnnotationsAndDefaultTest
 */

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class InvisibleAnnotationsAndDefaultTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    @Retention(RetentionPolicy.CLASS)
    @Target({ElementType.TYPE, ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER})
    @interface Hidden { int value() default 1; }

    @Retention(RetentionPolicy.CLASS)
    @interface HiddenParam { int value(); }

    enum Color { RED, BLUE }

    @Retention(RetentionPolicy.RUNTIME)
    @interface Nested { int value(); }

    @Retention(RetentionPolicy.RUNTIME)
    @interface Defs {
        byte b() default 7;
        char c() default 'X';
        double d() default 2.5;
        float f() default 1.5f;
        int i() default 42;
        long j() default (1L << 40);
        short s() default -2;
        boolean z() default true;
        String str() default "hi";
        Color e() default Color.RED;
        Class<?> cls() default String.class;
        Nested nest() default @Nested(9);
        int[] arr() default {1, 2, 3};
    }

    @Hidden
    static class H {
        @Hidden int field;
        @Hidden void m(@HiddenParam(5) int p) { }
    }

    // Minimal reader for class/field/method attribute names.
    static final class AttrReader {
        final byte[] b; int pos;
        String[] utf;
        List<String> classAttrs = new ArrayList<String>();
        List<String> fieldAttrs = new ArrayList<String>();
        List<String> methodAttrs = new ArrayList<String>();

        AttrReader(byte[] b) throws Exception {
            this.b = b;
            DataInputStream d = new DataInputStream(new ByteArrayInputStream(b));
            d.readInt(); d.readUnsignedShort(); d.readUnsignedShort();
            int n = d.readUnsignedShort();
            utf = new String[n];
            for (int i = 1; i < n; i++) {
                int tag = d.readUnsignedByte();
                if (tag == 1) utf[i] = d.readUTF();
                else if (tag == 3 || tag == 4) d.readInt();
                else if (tag == 5 || tag == 6) { d.readLong(); i++; }
                else if (tag == 7 || tag == 8 || tag == 16 || tag == 19 || tag == 20) d.readUnsignedShort();
                else if (tag == 9 || tag == 10 || tag == 11 || tag == 12 || tag == 17 || tag == 18) {
                    d.readUnsignedShort(); d.readUnsignedShort();
                } else if (tag == 15) { d.readUnsignedByte(); d.readUnsignedShort(); }
                else throw new AssertionError("unknown cp tag " + tag);
            }
            d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
            int ifaces = d.readUnsignedShort();
            for (int i = 0; i < ifaces; i++) d.readUnsignedShort();
            int fields = d.readUnsignedShort();
            for (int i = 0; i < fields; i++) {
                d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
                int ac = d.readUnsignedShort();
                for (int j = 0; j < ac; j++) {
                    int ni = d.readUnsignedShort();
                    int len = d.readInt();
                    d.skipBytes(len);
                    fieldAttrs.add(utf[ni]);
                }
            }
            int methods = d.readUnsignedShort();
            for (int i = 0; i < methods; i++) {
                d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
                int ac = d.readUnsignedShort();
                for (int j = 0; j < ac; j++) {
                    int ni = d.readUnsignedShort();
                    int len = d.readInt();
                    d.skipBytes(len);
                    methodAttrs.add(utf[ni]);
                }
            }
            int ac = d.readUnsignedShort();
            for (int j = 0; j < ac; j++) {
                int ni = d.readUnsignedShort();
                int len = d.readInt();
                d.skipBytes(len);
                classAttrs.add(utf[ni]);
            }
        }
    }

    static byte[] resource(Class<?> c) throws Exception {
        String res = c.getName().replace('.', '/') + ".class";
        try (InputStream in = c.getClassLoader().getResourceAsStream(res)) {
            if (in == null) throw new AssertionError("resource not found: " + res);
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] buf = new byte[4096]; int n;
            while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
            return o.toByteArray();
        }
    }

    public static void main(String[] args) throws Exception {
        // The CLASS-retention annotations are actually in the class file.
        AttrReader r = new AttrReader(resource(H.class));
        check(r.classAttrs.contains("RuntimeInvisibleAnnotations"),
                "H class carries RuntimeInvisibleAnnotations");
        check(r.fieldAttrs.contains("RuntimeInvisibleAnnotations"),
                "H.field carries RuntimeInvisibleAnnotations");
        check(r.methodAttrs.contains("RuntimeInvisibleAnnotations"),
                "H.m carries RuntimeInvisibleAnnotations");
        check(r.methodAttrs.contains("RuntimeInvisibleParameterAnnotations"),
                "H.m carries RuntimeInvisibleParameterAnnotations");

        // Reflective APIs must not expose CLASS-retention annotations.
        check(H.class.getAnnotation(Hidden.class) == null
                && H.class.getDeclaredAnnotation(Hidden.class) == null
                && !H.class.isAnnotationPresent(Hidden.class),
                "class RuntimeInvisibleAnnotations not returned by reflection");
        check(H.class.getDeclaredField("field").getAnnotation(Hidden.class) == null
                && H.class.getDeclaredField("field").getDeclaredAnnotation(Hidden.class) == null,
                "field RuntimeInvisibleAnnotations not returned by reflection");
        Method m = H.class.getDeclaredMethod("m", int.class);
        check(m.getAnnotation(Hidden.class) == null
                && m.getDeclaredAnnotation(Hidden.class) == null,
                "method RuntimeInvisibleAnnotations not returned by reflection");
        java.lang.annotation.Annotation[][] pas = m.getParameterAnnotations();
        check(pas.length == 1 && pas[0].length == 0,
                "parameter RuntimeInvisibleParameterAnnotations not returned by reflection");

        // AnnotationDefault values for every element_value tag.
        AttrReader defs = new AttrReader(resource(Defs.class));
        int defaultCount = 0;
        for (String a : defs.methodAttrs) if ("AnnotationDefault".equals(a)) defaultCount++;
        check(defaultCount == 13,
                "Defs annotation type has AnnotationDefault on all 13 elements, got " + defaultCount);

        check(((Byte) Defs.class.getDeclaredMethod("b").getDefaultValue()).byteValue() == 7, "tag B default");
        check(((Character) Defs.class.getDeclaredMethod("c").getDefaultValue()).charValue() == 'X', "tag C default");
        check(((Double) Defs.class.getDeclaredMethod("d").getDefaultValue()).doubleValue() == 2.5, "tag D default");
        check(((Float) Defs.class.getDeclaredMethod("f").getDefaultValue()).floatValue() == 1.5f, "tag F default");
        check(((Integer) Defs.class.getDeclaredMethod("i").getDefaultValue()).intValue() == 42, "tag I default");
        check(((Long) Defs.class.getDeclaredMethod("j").getDefaultValue()).longValue() == (1L << 40), "tag J default");
        check(((Short) Defs.class.getDeclaredMethod("s").getDefaultValue()).shortValue() == -2, "tag S default");
        check(((Boolean) Defs.class.getDeclaredMethod("z").getDefaultValue()).booleanValue(), "tag Z default");
        check("hi".equals(Defs.class.getDeclaredMethod("str").getDefaultValue()), "tag s default");
        check(Defs.class.getDeclaredMethod("e").getDefaultValue() == Color.RED, "tag e default");
        check(Defs.class.getDeclaredMethod("cls").getDefaultValue() == String.class, "tag c default");
        Nested nest = (Nested) Defs.class.getDeclaredMethod("nest").getDefaultValue();
        check(nest != null && nest.value() == 9, "tag @ nested annotation default");
        int[] arr = (int[]) Defs.class.getDeclaredMethod("arr").getDefaultValue();
        check(java.util.Arrays.equals(arr, new int[]{1, 2, 3}), "tag [ array default");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
