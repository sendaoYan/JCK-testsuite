/*
 * @test
 * @summary JLS 13.1: the binary name of a type variable declared by a generic class is
 *          the binary name of its immediately enclosing class followed by $ and
 *          the simple name of the type variable; the class file records the type
 *          parameter simple name in the enclosing class's Signature attribute
 *          (and similarly for a type variable declared by a generic method).
 * @run main TypeVariableBinaryNameSignature
 */

import java.lang.classfile.Attributes;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.MethodModel;
import java.lang.classfile.attribute.SignatureAttribute;
import java.lang.reflect.Method;
public class TypeVariableBinaryNameSignature {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        check(C.class.getName().equals("TypeVariableBinaryNameSignature$C"),
                "generic class binary name: " + C.class.getName());
        check(C.class.getTypeParameters().length == 1
                && C.class.getTypeParameters()[0].getName().equals("T"),
                "class type variable simple name is T");

        ClassFile cf = ClassFile.of();
        ClassModel cm = cf.parse(TypeVariableBinaryNameSignature.class
                .getResourceAsStream("TypeVariableBinaryNameSignature$C.class").readAllBytes());
        String classSig = cm.findAttribute(Attributes.signature())
                .map(SignatureAttribute::signature).map(x -> x.stringValue()).orElse(null);
        check("<T:Ljava/lang/Object;>Ljava/lang/Object;".equals(classSig),
                "class Signature attribute records T: " + classSig);

        Method erased = C.class.getDeclaredMethod("m", Object.class);
        check(erased.getTypeParameters().length == 1
                && erased.getTypeParameters()[0].getName().equals("U"),
                "method type variable simple name is U");
        check(erased.getReturnType() == Object.class, "erased return type is Object");
        MethodModel mm = cm.methods().stream()
                .filter(x -> x.methodName().stringValue().equals("m"))
                .findFirst().orElseThrow();
        String methodSig = mm.findAttribute(Attributes.signature())
                .map(SignatureAttribute::signature).map(x -> x.stringValue()).orElse(null);
        check("<U:Ljava/lang/Object;>(TU;)TU;".equals(methodSig),
                "method Signature attribute records U: " + methodSig);
        System.out.println("PASS (" + passed + " assertions)");
    }

    static class C<T> {
        <U> U m(U u) { return u; }
    }
}
