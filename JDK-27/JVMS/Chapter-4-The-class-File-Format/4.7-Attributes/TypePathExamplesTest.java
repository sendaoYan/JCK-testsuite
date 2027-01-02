/*
 * @test
 * @summary JVMS 4.7.20.2: the type_path kind values 0 (array), 1 (nested
 *          type), 2 (wildcard bound) and 3 (type argument) with
 *          type_argument_index rules, exercised through all examples of
 *          Tables 4.7.20.2-B..H; and Code-level type annotation target_type
 *          0x40..0x4B with their target_info values on instruction boundaries.
 * @run main TypePathExamplesTest
 */

import java.io.InputStream;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.List;
import java.util.Map;
import java.lang.classfile.Attributes;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.CodeElement;
import java.lang.classfile.FieldModel;
import java.lang.classfile.Instruction;
import java.lang.classfile.MethodModel;
import java.lang.classfile.Opcode;
import java.lang.classfile.TypeAnnotation;
import java.lang.classfile.TypeAnnotation.CatchTarget;
import java.lang.classfile.TypeAnnotation.LocalVarTarget;
import java.lang.classfile.TypeAnnotation.OffsetTarget;
import java.lang.classfile.TypeAnnotation.TypeArgumentTarget;
import java.lang.classfile.attribute.CodeAttribute;
import java.lang.classfile.attribute.RuntimeVisibleTypeAnnotationsAttribute;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
        class Middle<T> {
            class Inner<U> {}
        }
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

    static class Box<T> {
        Box() {}
        Box(T t) {}
        static <U> Box<U> make() { return new Box<>(); }
    }

    static class GC { <T> GC(T t) {} }

    static class CodeSample {
        void code() throws Exception {
            @A String local = "x";
            try (java.io.@A ByteArrayInputStream in =
                     new java.io.ByteArrayInputStream(new byte[0])) {
            } catch (@A RuntimeException e) { }
            boolean isStr = local instanceof @A String;
            Object obj = new @A Object();
            java.util.function.Supplier<String> ctorRef = @A String::new;
            java.util.function.Function<String, String> methRef = @A String::trim;
            Object raw = local;
            String cast = (@A String) raw;
            Box<@A String> g1 = new <@A String> Box<String>();
            Box<@A String> g2 = Box.<@A String>make();
            java.util.function.Supplier<Box<String>> cr = Box<@A String>::new;
            java.util.function.Function<String, GC> cr2 = GC::<@A String>new;
            java.util.function.Supplier<Box<String>> mr = Box::<@A String>make;
        }
    }

    static byte[] resource(String name) throws Exception {
        try (InputStream in = TypePathExamplesTest.class.getResourceAsStream(name)) {
            if (in == null) throw new AssertionError("resource not found: " + name);
            return in.readAllBytes();
        }
    }

    static String letter(TypeAnnotation ta) {
        String desc = ta.annotation().className().stringValue();
        int dollar = desc.lastIndexOf('$');
        int semi = desc.lastIndexOf(';');
        return desc.substring(dollar + 1, semi);
    }

    static String pathString(TypeAnnotation ta) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (TypeAnnotation.TypePathComponent p : ta.targetPath()) {
            int kind = p.typePathKind().tag();
            int arg = p.typeArgumentIndex();
            check(kind >= 0 && kind <= 3, "type_path_kind in 0..3, got " + kind);
            if (kind != 3) check(arg == 0, "type_argument_index must be 0 for kind " + kind + ", got " + arg);
            else check(arg >= 0 && arg < 2, "type_argument_index plausible, got " + arg);
            if (!first) sb.append(',');
            first = false;
            sb.append(kind).append(':').append(arg);
        }
        return sb.toString();
    }

    static Map<String, String> fieldPaths(FieldModel fm) {
        List<TypeAnnotation> tas = fm.findAttribute(Attributes.runtimeVisibleTypeAnnotations())
                .map(RuntimeVisibleTypeAnnotationsAttribute::annotations)
                .orElse(List.of());
        Map<String, String> m = new HashMap<>();
        for (TypeAnnotation ta : tas) {
            check(ta.targetInfo().targetType().targetTypeValue() == 0x13,
                    "field type annotation target_type 0x13, got "
                    + Integer.toHexString(ta.targetInfo().targetType().targetTypeValue()));
            String k = letter(ta);
            check(!m.containsKey(k), "duplicate annotation " + k + " on field " + fm.fieldName().stringValue());
            m.put(k, pathString(ta));
        }
        return m;
    }

    static Map<String, String> expected(String... kv) {
        Map<String, String> m = new HashMap<>();
        for (int i = 0; i < kv.length; i += 2) m.put(kv[i], kv[i + 1]);
        return m;
    }

    public static void main(String[] args) throws Exception {
        ClassModel holder = ClassFile.of().parse(resource("TypePathExamplesTest$Holder.class"));
        Map<String, FieldModel> fields = new HashMap<>();
        for (FieldModel f : holder.fields()) fields.put(f.fieldName().stringValue(), f);

        check(fieldPaths(fields.get("tableB")).equals(expected(
                "A", "", "B", "3:0", "C", "3:0,2:0", "D", "3:1", "E", "3:1,3:0")),
                "Table 4.7.20.2-B paths: " + fieldPaths(fields.get("tableB")));
        check(fieldPaths(fields.get("tableC")).equals(expected(
                "F", "", "G", "0:0", "H", "0:0,0:0", "I", "0:0,0:0,0:0")),
                "Table 4.7.20.2-C paths: " + fieldPaths(fields.get("tableC")));
        check(fieldPaths(fields.get("tableD")).equals(expected(
                "A", "", "B", "3:0", "C", "3:0,3:0", "D", "3:0,3:0,0:0",
                "E", "3:0,3:0,0:0,0:0", "F", "3:0,3:0,0:0,0:0,0:0")),
                "Table 4.7.20.2-D paths: " + fieldPaths(fields.get("tableD")));
        check(fieldPaths(fields.get("tableE")).equals(expected(
                "A", "", "B", "1:0", "C", "1:0,1:0")),
                "Table 4.7.20.2-E paths: " + fieldPaths(fields.get("tableE")));
        check(fieldPaths(fields.get("tableF")).equals(expected(
                "A", "", "B", "1:0")),
                "Table 4.7.20.2-F paths: " + fieldPaths(fields.get("tableF")));
        check(fieldPaths(fields.get("tableG")).equals(expected(
                "A", "")),
                "Table 4.7.20.2-G paths: " + fieldPaths(fields.get("tableG")));
        check(fieldPaths(fields.get("tableH")).equals(expected(
                "A", "1:0,3:0", "B", "1:0,3:0,1:0",
                "C", "1:0,1:0,3:0", "D", "1:0,1:0,3:0,0:0")),
                "Table 4.7.20.2-H paths: " + fieldPaths(fields.get("tableH")));

        // Code-level targets 0x40..0x4B and their target_info.
        ClassModel cs = ClassFile.of().parse(resource("TypePathExamplesTest$CodeSample.class"));
        MethodModel cm = cs.methods().stream().filter(m -> m.methodName().equalsString("code"))
                .findFirst().orElseThrow();
        CodeAttribute code = cm.findAttribute(Attributes.code()).orElseThrow();
        List<TypeAnnotation> ctas = code.findAttribute(Attributes.runtimeVisibleTypeAnnotations())
                .map(RuntimeVisibleTypeAnnotationsAttribute::annotations)
                .orElse(List.of());

        Map<Integer, Opcode> ops = new HashMap<>();
        int[] off = {0};
        code.forEach(e -> {
            if (e instanceof Instruction ins) {
                ops.put(off[0], ins.opcode());
                off[0] += ins.sizeInBytes();
            }
        });
        int codeLen = code.codeLength();
        check(off[0] == codeLen, "instruction sizes cover code array");

        Set<Integer> targets = new HashSet<>();
        for (TypeAnnotation ta : ctas) {
            TypeAnnotation.TargetInfo ti = ta.targetInfo();
            int tt = ti.targetType().targetTypeValue();
            targets.add(tt);
            if (tt == 0x40 || tt == 0x41) {
                check(ti instanceof LocalVarTarget, "0x" + Integer.toHexString(tt) + " uses LocalVarTarget");
                for (TypeAnnotation.LocalVarTargetInfo info : ((LocalVarTarget) ti).table()) {
                    int start = code.labelToBci(info.startLabel());
                    int end = code.labelToBci(info.endLabel());
                    check(ops.containsKey(start), "local target start is instruction boundary: " + start);
                    check(end > start && end <= codeLen && (end == codeLen || ops.containsKey(end)),
                            "local target end valid: " + end);
                    check(info.index() >= 0 && info.index() < code.maxLocals(),
                            "local target index within max_locals: " + info.index());
                }
            } else if (tt == 0x42) {
                check(ti instanceof CatchTarget, "0x42 uses CatchTarget");
                check(((CatchTarget) ti).exceptionTableIndex() < code.exceptionHandlers().size(),
                        "catch target index within exception table");
            } else if (tt >= 0x43 && tt <= 0x46) {
                check(ti instanceof OffsetTarget, "0x" + Integer.toHexString(tt) + " uses OffsetTarget");
                int bci = code.labelToBci(((OffsetTarget) ti).target());
                check(ops.containsKey(bci), "offset target is instruction boundary: " + bci);
            } else if (tt >= 0x47 && tt <= 0x4B) {
                check(ti instanceof TypeArgumentTarget,
                        "0x" + Integer.toHexString(tt) + " uses TypeArgumentTarget");
                TypeArgumentTarget tat = (TypeArgumentTarget) ti;
                int bci = code.labelToBci(tat.target());
                check(ops.containsKey(bci), "type argument target is instruction boundary: " + bci);
                check(tat.typeArgumentIndex() >= 0, "type argument index non-negative");
            } else {
                throw new AssertionError("unexpected code target_type 0x" + Integer.toHexString(tt));
            }
        }
        for (int tt = 0x40; tt <= 0x4B; tt++) {
            check(targets.contains(tt), "code target_type 0x" + Integer.toHexString(tt) + " present; have " + targets);
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
