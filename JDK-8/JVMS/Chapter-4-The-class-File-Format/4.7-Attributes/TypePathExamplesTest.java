/*
 * @test
 * @summary JVMS 4.7.20.2: type_path kinds 0 (array), 1 (nested type),
 *          2 (wildcard bound) and 3 (type argument) with type_argument_index
 *          rules, exercised through the specification examples of Tables
 *          4.7.20.2-B..H; annotations land on the corresponding AnnotatedType
 *          nodes (array/parameterized reflection view) and the encoded
 *          type_path arrays match the tables.
 * @run main TypePathExamplesTest
 */

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.AnnotatedArrayType;
import java.lang.reflect.AnnotatedParameterizedType;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.AnnotatedWildcardType;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TypePathExamplesTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE_USE) @interface A {}
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE_USE) @interface B {}
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE_USE) @interface C {}
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE_USE) @interface D {}
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE_USE) @interface E {}
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE_USE) @interface F {}
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE_USE) @interface G {}
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE_USE) @interface H {}
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE_USE) @interface I {}

    static class Foo { class Bar {} }
    static class Outer {
        class Middle { class Inner {} }
        static class MiddleStatic {
            class Inner {}
            static class InnerStatic {}
        }
    }
    static class OuterH {
        class Middle<T> { class Inner<U> {} }
    }

    static class Holder {
        // Table 4.7.20.2-B
        @A Map<@B ? extends @C String, @D List<@E Object>> tableB;
        // Table 4.7.20.2-C
        @I String @F [] @G [] @H [] tableC;
        // Table 4.7.20.2-D
        @A List<@B Comparable<@F Object @C [] @D [] @E []>> tableD;
        // Table 4.7.20.2-E
        @A Outer.@B Middle.@C Inner tableE;
        // Table 4.7.20.2-F
        Outer.@A MiddleStatic.@B Inner tableF;
        // Table 4.7.20.2-G
        Outer.MiddleStatic.@A InnerStatic tableG;
        // Table 4.7.20.2-H
        OuterH.Middle<@A Foo.@B Bar>.Inner<@D String @C []> tableH;
    }

    static final class Cf {
        final byte[] b; int pos;
        String[] utf;
        Cf(byte[] b) { this.b = b; }
        int u1() { return b[pos++] & 0xff; }
        int u2() { int v = ((b[pos] & 0xff) << 8) | (b[pos + 1] & 0xff); pos += 2; return v; }
        int u4() {
            int v = ((b[pos] & 0xff) << 24) | ((b[pos + 1] & 0xff) << 16)
                  | ((b[pos + 2] & 0xff) << 8) | (b[pos + 3] & 0xff);
            pos += 4; return v;
        }
        String utf8() {
            int n = u2();
            String s = new String(b, pos, n, java.nio.charset.StandardCharsets.UTF_8);
            pos += n; return s;
        }
        void parseCp() {
            int count = u2();
            utf = new String[count];
            for (int i = 1; i < count; i++) {
                int tag = u1();
                switch (tag) {
                    case 1: utf[i] = utf8(); break;
                    case 3: case 4: u4(); break;
                    case 5: case 6: u4(); u4(); i++; break;
                    case 7: case 8: case 16: case 19: case 20: u2(); break;
                    case 9: case 10: case 11: case 12: case 17: case 18: u2(); u2(); break;
                    case 15: u1(); u2(); break;
                    default: throw new AssertionError("unknown cp tag " + tag);
                }
            }
        }
        void skipElementValue() {
            int tag = u1();
            switch (tag) {
                case 'B': case 'C': case 'D': case 'F': case 'I': case 'J':
                case 'S': case 'Z': case 's': case 'c':
                    u2(); break;
                case 'e': u2(); u2(); break;
                case '@':
                    u2();
                    int pairs = u2();
                    for (int i = 0; i < pairs; i++) { u2(); skipElementValue(); }
                    break;
                case '[':
                    int n = u2();
                    for (int i = 0; i < n; i++) skipElementValue();
                    break;
                default: throw new AssertionError("unknown element_value tag " + tag);
            }
        }
    }

    static byte[] resource(String res) throws Exception {
        try (InputStream in = TypePathExamplesTest.class.getResourceAsStream(res)) {
            if (in == null) throw new AssertionError("resource not found: " + res);
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] buf = new byte[4096]; int n;
            while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
            return o.toByteArray();
        }
    }

    static String letter(String descriptor) {
        int dollar = descriptor.lastIndexOf('$');
        int semi = descriptor.lastIndexOf(';');
        return descriptor.substring(dollar + 1, semi);
    }

    // Parses RuntimeVisibleTypeAnnotations on each field and returns
    // fieldName -> (annotation letter -> path string "kind:arg,...").
    static Map<String, Map<String, String>> fieldPaths(byte[] bytes) {
        Cf cf = new Cf(bytes);
        cf.u4(); cf.u2(); cf.u2();
        cf.parseCp();
        cf.u2(); cf.u2(); cf.u2();
        int ifaces = cf.u2();
        for (int i = 0; i < ifaces; i++) cf.u2();
        int fields = cf.u2();
        Map<String, Map<String, String>> out = new LinkedHashMap<String, Map<String, String>>();
        for (int i = 0; i < fields; i++) {
            cf.u2();
            String fname = cf.utf[cf.u2()];
            cf.u2();
            int ac = cf.u2();
            Map<String, String> paths = new HashMap<String, String>();
            for (int a = 0; a < ac; a++) {
                String aname = cf.utf[cf.u2()];
                int len = cf.u4();
                int end = cf.pos + len;
                if ("RuntimeVisibleTypeAnnotations".equals(aname)) {
                    int num = cf.u2();
                    for (int n = 0; n < num; n++) {
                        int targetType = cf.u1();
                        check(targetType == 0x13,
                                fname + " type annotation target_type 0x13, got 0x"
                                + Integer.toHexString(targetType));
                        int pathLen = cf.u1();
                        StringBuilder sb = new StringBuilder();
                        for (int p = 0; p < pathLen; p++) {
                            int kind = cf.u1();
                            int arg = cf.u1();
                            check(kind >= 0 && kind <= 3,
                                    fname + " type_path_kind in 0..3, got " + kind);
                            if (kind != 3) {
                                check(arg == 0,
                                        fname + " type_argument_index must be 0 for kind "
                                        + kind + ", got " + arg);
                            } else {
                                check(arg >= 0, fname + " type_argument_index >= 0");
                            }
                            if (sb.length() > 0) sb.append(',');
                            sb.append(kind).append(':').append(arg);
                        }
                        int typeIdx = cf.u2();
                        String letter = letter(cf.utf[typeIdx]);
                        check(!paths.containsKey(letter),
                                "duplicate annotation " + letter + " on field " + fname);
                        paths.put(letter, sb.toString());
                        int pairs = cf.u2();
                        for (int p = 0; p < pairs; p++) { cf.u2(); cf.skipElementValue(); }
                    }
                }
                cf.pos = end;
            }
            out.put(fname, paths);
        }
        return out;
    }

    static Map<String, String> expected(String... kv) {
        Map<String, String> m = new HashMap<String, String>();
        for (int i = 0; i < kv.length; i += 2) m.put(kv[i], kv[i + 1]);
        return m;
    }

    public static void main(String[] args) throws Exception {
        byte[] bytes = resource("TypePathExamplesTest$Holder.class");
        Map<String, Map<String, String>> paths = fieldPaths(bytes);

        check(paths.get("tableB").equals(expected(
                "A", "", "B", "3:0", "C", "3:0,2:0", "D", "3:1", "E", "3:1,3:0")),
                "Table 4.7.20.2-B paths: " + paths.get("tableB"));
        check(paths.get("tableC").equals(expected(
                "F", "", "G", "0:0", "H", "0:0,0:0", "I", "0:0,0:0,0:0")),
                "Table 4.7.20.2-C paths: " + paths.get("tableC"));
        check(paths.get("tableD").equals(expected(
                "A", "", "B", "3:0", "C", "3:0,3:0", "D", "3:0,3:0,0:0",
                "E", "3:0,3:0,0:0,0:0", "F", "3:0,3:0,0:0,0:0,0:0")),
                "Table 4.7.20.2-D paths: " + paths.get("tableD"));
        check(paths.get("tableE").equals(expected(
                "A", "", "B", "1:0", "C", "1:0,1:0")),
                "Table 4.7.20.2-E paths: " + paths.get("tableE"));
        check(paths.get("tableF").equals(expected(
                "A", "", "B", "1:0")),
                "Table 4.7.20.2-F paths: " + paths.get("tableF"));
        check(paths.get("tableG").equals(expected("A", "")),
                "Table 4.7.20.2-G paths: " + paths.get("tableG"));
        check(paths.get("tableH").equals(expected(
                "A", "1:0,3:0", "B", "1:0,3:0,1:0",
                "C", "1:0,1:0,3:0", "D", "1:0,1:0,3:0,0:0")),
                "Table 4.7.20.2-H paths: " + paths.get("tableH"));

        // Reflection view: the annotations land on the matching AnnotatedType
        // nodes for the parameterized and array examples.
        Field tableB = Holder.class.getDeclaredField("tableB");
        AnnotatedParameterizedType rootB = (AnnotatedParameterizedType) tableB.getAnnotatedType();
        check(rootB.getAnnotation(A.class) != null, "tableB root carries @A");
        AnnotatedType arg0 = rootB.getAnnotatedActualTypeArguments()[0];
        check(arg0 instanceof AnnotatedWildcardType && arg0.getAnnotation(B.class) != null,
                "tableB first type argument is wildcard carrying @B");
        AnnotatedType upper = ((AnnotatedWildcardType) arg0).getAnnotatedUpperBounds()[0];
        check(upper.getAnnotation(C.class) != null, "wildcard upper bound carries @C");
        AnnotatedType arg1 = rootB.getAnnotatedActualTypeArguments()[1];
        check(arg1 instanceof AnnotatedParameterizedType && arg1.getAnnotation(D.class) != null,
                "tableB second type argument is List carrying @D");
        AnnotatedType arg1arg0 = ((AnnotatedParameterizedType) arg1).getAnnotatedActualTypeArguments()[0];
        check(arg1arg0.getAnnotation(E.class) != null, "List<@E Object> argument carries @E");

        Field tableC = Holder.class.getDeclaredField("tableC");
        AnnotatedArrayType arr = (AnnotatedArrayType) tableC.getAnnotatedType();
        check(arr.getAnnotation(F.class) != null, "tableC outer array carries @F");
        AnnotatedType comp1 = arr.getAnnotatedGenericComponentType();
        check(comp1 instanceof AnnotatedArrayType && comp1.getAnnotation(G.class) != null,
                "tableC first component array carries @G");
        AnnotatedType comp2 = ((AnnotatedArrayType) comp1).getAnnotatedGenericComponentType();
        check(comp2 instanceof AnnotatedArrayType && comp2.getAnnotation(H.class) != null,
                "tableC second component array carries @H");
        AnnotatedType comp3 = ((AnnotatedArrayType) comp2).getAnnotatedGenericComponentType();
        check(comp3.getAnnotation(I.class) != null, "tableC element type String carries @I");

        // Nested type annotations (Table E): JDK-8 reflection exposes only the
        // outermost annotation, while the encoded type_path arrays above verify
        // all nested positions (@A, @B, @C).
        Field tableE = Holder.class.getDeclaredField("tableE");
        check(tableE.getAnnotatedType().getAnnotation(C.class) != null,
                "tableE outermost annotated type carries @C");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
