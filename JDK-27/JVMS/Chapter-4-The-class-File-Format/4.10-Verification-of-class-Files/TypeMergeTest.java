/*
 * @test
 * @summary JVMS 4.10.1.2: the null type is assignable to every reference type,
 *          and at a control-flow merge the verifier records a reference type
 *          to which both incoming branch types are assignable.  The
 *          StackMapTable for nullOrString merges null with String into a
 *          supertype of String, and the StackMapTable for stringOrInteger
 *          merges String and Integer into a common supertype (such as
 *          java/io/Serializable or java/lang/Object) to which both are
 *          assignable.
 * @run main TypeMergeTest
 */

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.classfile.Attributes;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.MethodModel;
import java.lang.classfile.attribute.CodeAttribute;
import java.lang.classfile.attribute.StackMapFrameInfo;
import java.lang.classfile.attribute.StackMapTableAttribute;
import java.util.ArrayList;
import java.util.List;

public class TypeMergeTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // null merges with a reference type at the join of the conditional: the
    // verifier treats null as a subtype of every reference type.
    static Object nullOrString(boolean b) {
        return b ? null : "hello";
    }

    // String and Integer merge to a common supertype chosen by javac.
    static Object stringOrInteger(boolean b) {
        return b ? "hello" : Integer.valueOf(42);
    }

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    // Returns a reference type appearing on the stack of a StackMapTable
    // frame of the named method to which every branch type is assignable.
    static Class<?> findMergedSupertype(ClassModel cm, String methodName,
                                        Class<?>... branchTypes) throws Exception {
        MethodModel mm = cm.methods().stream()
                .filter(m -> m.methodName().equalsString(methodName))
                .findFirst().orElseThrow(() -> new AssertionError("method not found: " + methodName));
        CodeAttribute code = mm.findAttribute(Attributes.code()).orElseThrow();
        StackMapTableAttribute smt = code.findAttribute(Attributes.stackMapTable()).orElseThrow();
        List<String> seen = new ArrayList<>();
        for (StackMapFrameInfo frame : smt.entries()) {
            for (StackMapFrameInfo.VerificationTypeInfo v : frame.stack()) {
                if (v instanceof StackMapFrameInfo.ObjectVerificationTypeInfo obj) {
                    String internal = obj.className().asInternalName();
                    seen.add(internal);
                    Class<?> c = Class.forName(internal.replace('/', '.'));
                    boolean all = true;
                    for (Class<?> b : branchTypes) {
                        if (!c.isAssignableFrom(b)) { all = false; break; }
                    }
                    if (all) return c;
                }
            }
        }
        throw new AssertionError("no common supertype for " + methodName
                + " in StackMapTable frames; stack types: " + seen);
    }

    public static void main(String[] args) throws Exception {
        // Runtime behavior of both merges.
        check(nullOrString(true) == null, "null branch must yield null");
        check("hello".equals(nullOrString(false)), "reference branch must yield the string");
        Object m1 = stringOrInteger(true);
        Object m2 = stringOrInteger(false);
        check("hello".equals(m1) && m1 instanceof String && !(m1 instanceof Integer),
                "true branch yields the String");
        check(Integer.valueOf(42).equals(m2) && m2 instanceof Integer && !(m2 instanceof String),
                "false branch yields the Integer");

        // Inspect the verifier's merge type recorded in StackMapTable.
        byte[] self;
        try (InputStream in = TypeMergeTest.class.getResourceAsStream("TypeMergeTest.class")) {
            self = readAll(in);
        }
        ClassModel cm = ClassFile.of().parse(self);

        // null is assignable to String, so the merged verification type is a
        // supertype of String (String itself or a supertype).
        Class<?> nullMerge = findMergedSupertype(cm, "nullOrString", String.class);
        check(nullMerge.isAssignableFrom(String.class),
                "null/String merge type " + nullMerge.getName() + " accepts String");

        // String and Integer merge to a common supertype accepted by the
        // verifier for both branches.
        Class<?> common = findMergedSupertype(cm, "stringOrInteger",
                String.class, Integer.class);
        check(common.isAssignableFrom(String.class) && common.isAssignableFrom(Integer.class),
                "String/Integer merge type " + common.getName()
                + " is a common supertype of both branches");
        check(common != Integer.class && common != String.class,
                "merge type is not one of the branch types");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
