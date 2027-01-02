/*
 * @test
 * @summary JVMS 4.7.16.1: the element_value tag determines the union item and
 *          constant type: B/C/S/Z/I use CONSTANT_Integer, D CONSTANT_Double,
 *          F CONSTANT_Float, J CONSTANT_Long, s CONSTANT_Utf8, e an enum
 *          constant (type descriptor + name), c a class literal return
 *          descriptor (including V/I), @ a nested annotation and [ an array.
 *          RuntimeInvisible annotations are not exposed through reflection but
 *          are present in the class file; parameter annotations are exposed
 *          per parameter.
 * @run main ElementValueStructureTest
 */

import java.io.InputStream;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.classfile.Annotation;
import java.lang.classfile.AnnotationElement;
import java.lang.classfile.AnnotationValue;
import java.lang.classfile.Attributes;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.FieldModel;
import java.lang.classfile.MethodModel;
import java.lang.classfile.attribute.RuntimeInvisibleAnnotationsAttribute;
import java.lang.classfile.attribute.RuntimeInvisibleParameterAnnotationsAttribute;
import java.lang.classfile.attribute.RuntimeVisibleAnnotationsAttribute;
import java.lang.classfile.attribute.RuntimeVisibleParameterAnnotationsAttribute;
import java.lang.classfile.constantpool.DoubleEntry;
import java.lang.classfile.constantpool.FloatEntry;
import java.lang.classfile.constantpool.IntegerEntry;
import java.lang.classfile.constantpool.LongEntry;
import java.lang.classfile.constantpool.Utf8Entry;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ElementValueStructureTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    @Retention(RetentionPolicy.RUNTIME)
    @interface Nested { int value(); }

    enum Color { RED, BLUE }

    @Retention(RetentionPolicy.RUNTIME)
    @interface All {
        byte b(); char c(); double d(); float f(); int i(); long j(); short s(); boolean z();
        String str(); Color e(); Class<?> cls(); Nested nest(); int[] arr();
        Class<?> intCls(); Class<?> voidCls(); Class<?> objCls(); Class<?> arrCls();
    }

    @All(b = 7, c = 'X', d = 2.5, f = 1.5f, i = 42, j = 1L << 40, s = -2, z = true,
         str = "hi", e = Color.RED, cls = String.class, nest = @Nested(9), arr = {1, 2, 3},
         intCls = int.class, voidCls = void.class, objCls = Object.class,
         arrCls = String[].class)
    static class Target { }

    @Retention(RetentionPolicy.CLASS)
    @interface Hidden { int x() default 0; }

    @Retention(RetentionPolicy.CLASS)
    @interface HiddenParam { int value(); }

    @Retention(RetentionPolicy.RUNTIME)
    @interface ParamA { String value(); }

    @Hidden
    static class HiddenTarget {
        @Hidden int field;
        @Hidden void m() { }
    }

    static class ParamTarget {
        void method(@ParamA("p") String s, @HiddenParam(1) int i) { }
    }

    static byte[] resource(String name) throws Exception {
        try (InputStream in = ElementValueStructureTest.class.getResourceAsStream(name)) {
            if (in == null) throw new AssertionError("resource not found: " + name);
            return in.readAllBytes();
        }
    }

    static AnnotationValue element(Annotation a, String name) {
        for (AnnotationElement e : a.elements()) {
            if (e.name().stringValue().equals(name)) return e.value();
        }
        throw new AssertionError("annotation element " + name + " not found");
    }

    public static void main(String[] args) throws Exception {
        // Reflection reads back all element types.
        All a = Target.class.getAnnotation(All.class);
        check(a != null, "Target has @All");
        check(a.b() == 7 && a.c() == 'X' && a.d() == 2.5 && a.f() == 1.5f
                && a.i() == 42 && a.j() == (1L << 40) && a.s() == -2 && a.z()
                && a.str().equals("hi") && a.e() == Color.RED && a.cls() == String.class
                && a.nest().value() == 9
                && java.util.Arrays.equals(a.arr(), new int[]{1, 2, 3})
                && a.intCls() == int.class && a.voidCls() == void.class
                && a.objCls() == Object.class && a.arrCls() == String[].class,
                "reflection values match annotation elements");

        // ClassFile API sees each tag and the appropriate constant pool type.
        ClassModel tm = ClassFile.of().parse(
                resource("ElementValueStructureTest$Target.class"));
        RuntimeVisibleAnnotationsAttribute rva = tm.findAttribute(Attributes.runtimeVisibleAnnotations())
                .orElseThrow(() -> new AssertionError("RuntimeVisibleAnnotations missing"));
        check(rva.annotations().size() == 1, "one runtime visible annotation");
        Annotation ann = rva.annotations().get(0);
        check(ann.className().stringValue().endsWith("ElementValueStructureTest$All;"),
                "annotation type descriptor, got " + ann.className().stringValue());

        Map<String, AnnotationValue> vals = new HashMap<>();
        for (AnnotationElement e : ann.elements()) vals.put(e.name().stringValue(), e.value());
        check(vals.size() == 17, "17 element_value pairs, got " + vals.size());

        check(vals.get("b") instanceof AnnotationValue.OfByte
                && ((AnnotationValue.OfByte) vals.get("b")).constant() instanceof IntegerEntry
                && vals.get("b").tag() == AnnotationValue.TAG_BYTE, "tag B uses CONSTANT_Integer");
        check(vals.get("c") instanceof AnnotationValue.OfChar
                && ((AnnotationValue.OfChar) vals.get("c")).constant() instanceof IntegerEntry
                && vals.get("c").tag() == AnnotationValue.TAG_CHAR, "tag C uses CONSTANT_Integer");
        check(vals.get("s") instanceof AnnotationValue.OfShort
                && ((AnnotationValue.OfShort) vals.get("s")).constant() instanceof IntegerEntry
                && vals.get("s").tag() == AnnotationValue.TAG_SHORT, "tag S uses CONSTANT_Integer");
        check(vals.get("z") instanceof AnnotationValue.OfBoolean
                && ((AnnotationValue.OfBoolean) vals.get("z")).constant() instanceof IntegerEntry
                && vals.get("z").tag() == AnnotationValue.TAG_BOOLEAN, "tag Z uses CONSTANT_Integer");
        check(vals.get("i") instanceof AnnotationValue.OfInt
                && ((AnnotationValue.OfInt) vals.get("i")).constant() instanceof IntegerEntry
                && vals.get("i").tag() == AnnotationValue.TAG_INT, "tag I uses CONSTANT_Integer");
        check(vals.get("d") instanceof AnnotationValue.OfDouble
                && ((AnnotationValue.OfDouble) vals.get("d")).constant() instanceof DoubleEntry
                && vals.get("d").tag() == AnnotationValue.TAG_DOUBLE, "tag D uses CONSTANT_Double");
        check(vals.get("f") instanceof AnnotationValue.OfFloat
                && ((AnnotationValue.OfFloat) vals.get("f")).constant() instanceof FloatEntry
                && vals.get("f").tag() == AnnotationValue.TAG_FLOAT, "tag F uses CONSTANT_Float");
        check(vals.get("j") instanceof AnnotationValue.OfLong
                && ((AnnotationValue.OfLong) vals.get("j")).constant() instanceof LongEntry
                && vals.get("j").tag() == AnnotationValue.TAG_LONG, "tag J uses CONSTANT_Long");
        check(vals.get("str") instanceof AnnotationValue.OfString
                && ((AnnotationValue.OfString) vals.get("str")).constant() instanceof Utf8Entry
                && vals.get("str").tag() == AnnotationValue.TAG_STRING, "tag s uses CONSTANT_Utf8");

        AnnotationValue.OfEnum ev = (AnnotationValue.OfEnum) vals.get("e");
        check(ev.tag() == AnnotationValue.TAG_ENUM
                && ev.className().stringValue().endsWith("ElementValueStructureTest$Color;")
                && ev.constantName().stringValue().equals("RED"),
                "tag e enum descriptor and constant name: " + ev.className().stringValue()
                + "/" + ev.constantName().stringValue());

        AnnotationValue.OfClass cv = (AnnotationValue.OfClass) vals.get("cls");
        check(cv.tag() == AnnotationValue.TAG_CLASS
                && cv.className().stringValue().equals("Ljava/lang/String;"),
                "tag c String.class descriptor, got " + cv.className().stringValue());
        check(((AnnotationValue.OfClass) vals.get("intCls")).className().stringValue().equals("I"),
                "int.class descriptor I");
        check(((AnnotationValue.OfClass) vals.get("voidCls")).className().stringValue().equals("V"),
                "void.class descriptor V");
        check(((AnnotationValue.OfClass) vals.get("objCls")).className().stringValue()
                .equals("Ljava/lang/Object;"), "Object.class descriptor");
        check(((AnnotationValue.OfClass) vals.get("arrCls")).className().stringValue()
                .equals("[Ljava/lang/String;"), "String[].class descriptor");

        AnnotationValue.OfAnnotation nv = (AnnotationValue.OfAnnotation) vals.get("nest");
        check(nv.tag() == AnnotationValue.TAG_ANNOTATION
                && nv.annotation().className().stringValue().endsWith("ElementValueStructureTest$Nested;")
                && ((AnnotationValue.OfInt) element(nv.annotation(), "value")).intValue() == 9,
                "tag @ nested annotation value");
        AnnotationValue.OfArray av = (AnnotationValue.OfArray) vals.get("arr");
        check(av.tag() == AnnotationValue.TAG_ARRAY && av.values().size() == 3
                && ((AnnotationValue.OfInt) av.values().get(0)).intValue() == 1
                && ((AnnotationValue.OfInt) av.values().get(2)).intValue() == 3,
                "tag [ array values");

        // RuntimeInvisible annotations: present in the class file, invisible to reflection.
        ClassModel hm = ClassFile.of().parse(
                resource("ElementValueStructureTest$HiddenTarget.class"));
        check(HiddenTarget.class.getAnnotation(Hidden.class) == null,
                "CLASS retention annotation not visible via reflection on class");
        check(HiddenTarget.class.getDeclaredField("field").getAnnotation(Hidden.class) == null,
                "CLASS retention annotation not visible via reflection on field");
        check(HiddenTarget.class.getDeclaredMethod("m").getAnnotation(Hidden.class) == null,
                "CLASS retention annotation not visible via reflection on method");
        check(hm.findAttribute(Attributes.runtimeInvisibleAnnotations()).isPresent(),
                "HiddenTarget has RuntimeInvisibleAnnotations");
        FieldModel hf = hm.fields().stream().filter(f -> f.fieldName().equalsString("field"))
                .findFirst().orElseThrow();
        check(hf.findAttribute(Attributes.runtimeInvisibleAnnotations()).isPresent(),
                "field has RuntimeInvisibleAnnotations");
        MethodModel hmm = hm.methods().stream().filter(m -> m.methodName().equalsString("m"))
                .findFirst().orElseThrow();
        check(hmm.findAttribute(Attributes.runtimeInvisibleAnnotations()).isPresent(),
                "method has RuntimeInvisibleAnnotations");

        // Parameter annotations: visible returned by reflection, invisible only in class file.
        Method pm = ParamTarget.class.getDeclaredMethod("method", String.class, int.class);
        java.lang.annotation.Annotation[][] pas = pm.getParameterAnnotations();
        check(pas[0].length == 1 && pas[0][0] instanceof ParamA
                && ((ParamA) pas[0][0]).value().equals("p"),
                "visible parameter annotation returned by getParameterAnnotations");
        check(pas[1].length == 0, "CLASS retention parameter annotation not returned by reflection");
        ClassModel pmodel = ClassFile.of().parse(
                resource("ElementValueStructureTest$ParamTarget.class"));
        MethodModel pmm = pmodel.methods().stream().filter(m -> m.methodName().equalsString("method"))
                .findFirst().orElseThrow();
        RuntimeVisibleParameterAnnotationsAttribute rvpa = pmm
                .findAttribute(Attributes.runtimeVisibleParameterAnnotations())
                .orElseThrow(() -> new AssertionError("RuntimeVisibleParameterAnnotations missing"));
        check(rvpa.parameterAnnotations().size() == 2
                && rvpa.parameterAnnotations().get(0).size() == 1,
                "RuntimeVisibleParameterAnnotations has annotation on parameter 0");
        RuntimeInvisibleParameterAnnotationsAttribute ripa = pmm
                .findAttribute(Attributes.runtimeInvisibleParameterAnnotations())
                .orElseThrow(() -> new AssertionError("RuntimeInvisibleParameterAnnotations missing"));
        check(ripa.parameterAnnotations().size() == 2
                && ripa.parameterAnnotations().get(1).size() == 1,
                "RuntimeInvisibleParameterAnnotations has annotation on parameter 1");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
