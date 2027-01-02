/*
 * @test
 * @summary JLS 9.6.4.2: an annotation on the declaration of a local variable
 *          is never retained in the binary representation, while an annotation
 *          on the type of a local variable is retained when its annotation
 *          interface has a suitable retention policy.
 * @run main LocalVariableAnnotationRetention
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.attribute.RuntimeVisibleTypeAnnotationsAttribute;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class LocalVariableAnnotationRetention {
    @Target(ElementType.LOCAL_VARIABLE)
    @Retention(RetentionPolicy.RUNTIME)
    @interface LocalDeclOnly {}

    @Target(ElementType.TYPE_USE)
    @Retention(RetentionPolicy.RUNTIME)
    @interface LocalTypeUse {}

    static class Holder {
        void m() {
            @LocalDeclOnly int declOnly = 1;
            @LocalTypeUse int typeUse = 2;
            if (declOnly + typeUse < 0) throw new AssertionError();
        }
    }

    public static void main(String[] args) throws Exception {
        Path p = Path.of(LocalVariableAnnotationRetention.class
                .getResource("LocalVariableAnnotationRetention$Holder.class").toURI());
        ClassModel cm = ClassFile.of().parse(p);
        List<String> typeAnns = new ArrayList<>();
        List<String> declAnns = new ArrayList<>();
        cm.forEach(ce -> {
            if (ce instanceof java.lang.classfile.MethodModel mm) {
                mm.forEach(me -> {
                    if (me instanceof java.lang.classfile.attribute.RuntimeVisibleAnnotationsAttribute a)
                        a.annotations().forEach(an -> declAnns.add(an.className().stringValue()));
                    if (me instanceof java.lang.classfile.attribute.RuntimeInvisibleAnnotationsAttribute a)
                        a.annotations().forEach(an -> declAnns.add(an.className().stringValue()));
                });
                mm.code().ifPresent(code -> code.forEach(c -> {
                    if (c instanceof RuntimeVisibleTypeAnnotationsAttribute a)
                        a.annotations().forEach(ta -> typeAnns.add(ta.annotation().className().stringValue()));
                }));
            }
        });
        if (!typeAnns.contains("LLocalVariableAnnotationRetention$LocalTypeUse;"))
            throw new AssertionError("local variable type annotation not retained: " + typeAnns);
        if (typeAnns.size() != 1)
            throw new AssertionError("unexpected type annotations: " + typeAnns);
        if (declAnns.contains("LLocalVariableAnnotationRetention$LocalDeclOnly;"))
            throw new AssertionError("local declaration annotation retained: " + declAnns);
        System.out.println("PASS");
    }
}
