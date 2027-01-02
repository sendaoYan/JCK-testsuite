/*
 * @test
 * @summary JVMS 4.7.20.1/4.7.20.2: TypeAnnotations on class/method type
 *          parameters and bounds (0x00, 0x01, 0x11, 0x12), on fields with
 *          non-empty type paths (ARRAY, INNER_TYPE, WILDCARD, TYPE_ARGUMENT),
 *          and on Code-level targets (0x40 local variable, 0x41 resource,
 *          0x42 catch, 0x43 instanceof, 0x44 new, 0x45/0x46 method
 *          references, 0x47 cast, 0x48/0x49 type arguments of new/method
 *          invocation, 0x4A/0x4B type arguments of method references) carry
 *          the target_type, target_info and type_path required by Tables
 *          4.7.20-A/B and 4.7.20.2-A..H.
 * @run main TypeAnnotationCodeTargetsTest
 */

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.CodeElement;
import java.lang.classfile.Instruction;
import java.lang.classfile.Opcode;
import java.lang.classfile.TypeAnnotation;
import java.lang.classfile.TypeAnnotation.LocalVarTarget;
import java.lang.classfile.TypeAnnotation.LocalVarTargetInfo;
import java.lang.classfile.TypeAnnotation.OffsetTarget;
import java.lang.classfile.TypeAnnotation.TargetType;
import java.lang.classfile.TypeAnnotation.TypeArgumentTarget;
import java.lang.classfile.TypeAnnotation.TypeParameterBoundTarget;
import java.lang.classfile.TypeAnnotation.TypeParameterTarget;
import java.lang.classfile.TypeAnnotation.TypePathComponent;
import java.lang.classfile.attribute.CodeAttribute;
import java.lang.classfile.attribute.RuntimeVisibleTypeAnnotationsAttribute;
import java.lang.classfile.Attributes;
import java.lang.classfile.FieldModel;
import java.lang.classfile.MethodModel;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

public class TypeAnnotationCodeTargetsTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE_USE, ElementType.TYPE_PARAMETER})
    @interface A {}

    static class GBox<T> {
        GBox() {}
        GBox(T t) {}
        static <U> GBox<U> make() { return new GBox<>(); }
        T get() { return null; }
    }

    static class GC { <T> GC(T t) {} }

    static class Bound<@A T extends @A Number> {
        <@A U extends @A Number> void m() {}
    }

    static class Outer { class Inner {} }

    static class Sample {
        java.util.@A Map<@A String, @A Object> mapField;
        @A String[] arrField;
        String @A [] arrField2;
        java.util.List<@A ? extends String> wild1;
        java.util.List<? extends @A String> wild2;
        Outer.@A Inner nested;

        void code() throws Exception {
            @A String local = "x";
            try (java.io.@A ByteArrayInputStream in =
                     new java.io.ByteArrayInputStream(new byte[0])) {
            } catch (@A RuntimeException e) { }
            boolean isStr = local instanceof @A String;
            Object obj = new @A Object();
            Supplier<String> ctorRef = @A String::new;
            Function<String, String> methRef = @A String::trim;
            Object raw = local;
            String cast = (@A String) raw;
            GBox<@A String> g1 = new <@A String> GBox<String>();
            GBox<@A String> g2 = GBox.<@A String>make();
            Supplier<GBox<String>> cr = GBox<@A String>::new;
            Function<String, GC> cr2 = GC::<@A String>new;
            Supplier<GBox<String>> mr = GBox::<@A String>make;
        }
    }

    static byte[] resource(String name) throws Exception {
        try (InputStream in = TypeAnnotationCodeTargetsTest.class.getResourceAsStream(name)) {
            if (in == null) throw new AssertionError("resource not found: " + name);
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] buf = new byte[4096]; int n;
            while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
            return o.toByteArray();
        }
    }

    static List<TypeAnnotation> typeAnnotations(ClassModel cm, MethodModel mm, FieldModel fm,
                                                CodeAttribute code) {
        if (code != null) {
            return code.findAttribute(Attributes.runtimeVisibleTypeAnnotations())
                    .map(RuntimeVisibleTypeAnnotationsAttribute::annotations)
                    .orElse(List.of());
        }
        if (mm != null) {
            return mm.findAttribute(Attributes.runtimeVisibleTypeAnnotations())
                    .map(RuntimeVisibleTypeAnnotationsAttribute::annotations)
                    .orElse(List.of());
        }
        if (fm != null) {
            return fm.findAttribute(Attributes.runtimeVisibleTypeAnnotations())
                    .map(RuntimeVisibleTypeAnnotationsAttribute::annotations)
                    .orElse(List.of());
        }
        return cm.findAttribute(Attributes.runtimeVisibleTypeAnnotations())
                .map(RuntimeVisibleTypeAnnotationsAttribute::annotations)
                .orElse(List.of());
    }

    static String sig(TypeAnnotation ta) {
        TypeAnnotation.TargetInfo ti = ta.targetInfo();
        StringBuilder sb = new StringBuilder(
                String.format("%02X", ti.targetType().targetTypeValue()));
        if (ti instanceof TypeParameterTarget t) {
            sb.append(":p").append(t.typeParameterIndex());
        } else if (ti instanceof TypeParameterBoundTarget t) {
            sb.append(":p").append(t.typeParameterIndex())
              .append(":b").append(t.boundIndex());
        } else if (ti instanceof TypeAnnotation.CatchTarget t) {
            sb.append(":c").append(t.exceptionTableIndex());
        } else if (ti instanceof TypeArgumentTarget t) {
            sb.append(":a").append(t.typeArgumentIndex());
        }
        sb.append('|');
        boolean first = true;
        for (TypePathComponent p : ta.targetPath()) {
            if (!first) sb.append(',');
            first = false;
            sb.append(p.typePathKind().tag()).append(':').append(p.typeArgumentIndex());
        }
        return sb.toString();
    }

    static Set<String> sigs(List<TypeAnnotation> list) {
        Set<String> s = new HashSet<>();
        for (TypeAnnotation ta : list) s.add(sig(ta));
        return s;
    }

    static Map<Integer, Opcode> opcodes(CodeAttribute code) {
        Map<Integer, Opcode> map = new HashMap<>();
        int[] off = {0};
        code.forEach(e -> {
            if (e instanceof Instruction ins) {
                map.put(off[0], ins.opcode());
                off[0] += ins.sizeInBytes();
            }
        });
        return map;
    }

    static TypeAnnotation find(List<TypeAnnotation> list, String sig) {
        for (TypeAnnotation ta : list) if (sig(ta).equals(sig)) return ta;
        throw new AssertionError("type annotation " + sig + " not found; have " + sigs(list));
    }

    public static void main(String[] args) throws Exception {
        // --- Bound: class and method type parameters and bounds (0x00,0x01,0x11,0x12)
        ClassModel bound = ClassFile.of().parse(
                resource("TypeAnnotationCodeTargetsTest$Bound.class"));
        Set<String> cs = sigs(typeAnnotations(bound, null, null, null));
        check(cs.contains("00:p0|"), "class type parameter target 0x00: " + cs);
        check(cs.contains("11:p0:b0|"), "class type parameter bound target 0x11: " + cs);
        MethodModel bm = bound.methods().stream()
                .filter(m -> m.methodName().equalsString("m")).findFirst().orElseThrow();
        Set<String> ms = sigs(typeAnnotations(bound, bm, null, null));
        check(ms.contains("01:p0|"), "method type parameter target 0x01: " + ms);
        check(ms.contains("12:p0:b0|"), "method type parameter bound target 0x12: " + ms);

        // --- Sample fields: field target and non-empty type paths
        ClassModel sample = ClassFile.of().parse(
                resource("TypeAnnotationCodeTargetsTest$Sample.class"));
        Map<String, Set<String>> fieldSigs = new HashMap<>();
        for (FieldModel f : sample.fields()) {
            fieldSigs.put(f.fieldName().stringValue(), sigs(typeAnnotations(sample, null, f, null)));
        }
        check(fieldSigs.get("mapField").equals(Set.of("13|", "13|3:0", "13|3:1")),
                "Map field annotations and TYPE_ARGUMENT paths: " + fieldSigs.get("mapField"));
        check(fieldSigs.get("arrField").equals(Set.of("13|0:0")),
                "annotated element type has ARRAY path: " + fieldSigs.get("arrField"));
        check(fieldSigs.get("arrField2").equals(Set.of("13|")),
                "annotation on array type itself has empty path: " + fieldSigs.get("arrField2"));
        check(fieldSigs.get("wild1").equals(Set.of("13|3:0")),
                "wildcard type argument path: " + fieldSigs.get("wild1"));
        check(fieldSigs.get("wild2").equals(Set.of("13|3:0,2:0")),
                "wildcard bound path: " + fieldSigs.get("wild2"));
        check(fieldSigs.get("nested").equals(Set.of("13|1:0")),
                "inner type path: " + fieldSigs.get("nested"));

        // --- Sample.code: Code-level targets 0x40..0x4B
        MethodModel codeM = sample.methods().stream()
                .filter(m -> m.methodName().equalsString("code")).findFirst().orElseThrow();
        CodeAttribute code = codeM.findAttribute(Attributes.code()).orElseThrow();
        List<TypeAnnotation> codeTAs = typeAnnotations(sample, codeM, null, code);
        Set<String> cset = sigs(codeTAs);
        String[] required = {
            "40|", "41|", "42:c0|", "43|", "44|", "45|", "46|",
            "47:a0|", "48:a0|", "49:a0|", "4A:a0|", "4B:a0|"
        };
        for (String r : required) {
            check(cset.contains(r), "code type annotation " + r + " present; have " + cset);
        }
        check(cset.contains("45|3:0"), "constructor reference type argument path present");

        Map<Integer, Opcode> ops = opcodes(code);
        int codeLen = code.codeLength();
        int maxLocals = code.maxLocals();
        check(code.exceptionHandlers().size() >= 1, "catch target references exception table");

        // 0x40/0x41 local variable and resource targets: table entries valid.
        for (String s : new String[]{"40|", "41|"}) {
            TypeAnnotation ta = find(codeTAs, s);
            LocalVarTarget lv = (LocalVarTarget) ta.targetInfo();
            check(!lv.table().isEmpty(), s + " has local variable table entries");
            for (LocalVarTargetInfo info : lv.table()) {
                int start = code.labelToBci(info.startLabel());
                int end = code.labelToBci(info.endLabel());
                check(start >= 0 && start < codeLen && ops.containsKey(start),
                        s + " start_pc is an instruction boundary: " + start);
                check(end > start && end <= codeLen && (end == codeLen || ops.containsKey(end)),
                        s + " end_pc valid: " + end);
                check(info.index() >= 0 && info.index() < maxLocals,
                        s + " local index within max_locals: " + info.index());
            }
        }

        // Offset targets 0x43..0x46 and type-argument targets 0x47..0x4B.
        Object[][] expected = {
            {"43|", Opcode.INSTANCEOF, null},
            {"44|", Opcode.NEW, null},
            {"45|", Opcode.INVOKEDYNAMIC, null},
            {"45|3:0", Opcode.INVOKEDYNAMIC, null},
            {"46|", Opcode.INVOKEDYNAMIC, null},
            {"47:a0|", Opcode.CHECKCAST, 0},
            {"48:a0|", Opcode.NEW, 0},
            {"49:a0|", Opcode.INVOKESTATIC, 0},
            {"4A:a0|", Opcode.INVOKEDYNAMIC, 0},
            {"4B:a0|", Opcode.INVOKEDYNAMIC, 0}
        };
        for (Object[] e : expected) {
            String s = (String) e[0];
            Opcode want = (Opcode) e[1];
            TypeAnnotation ta = find(codeTAs, s);
            int bci;
            if (ta.targetInfo() instanceof OffsetTarget ot) {
                bci = code.labelToBci(ot.target());
            } else {
                bci = code.labelToBci(((TypeArgumentTarget) ta.targetInfo()).target());
            }
            check(ops.containsKey(bci), s + " offset is an instruction boundary: " + bci);
            check(ops.get(bci) == want,
                    s + " offset " + bci + " opcode " + ops.get(bci) + " expected " + want);
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
