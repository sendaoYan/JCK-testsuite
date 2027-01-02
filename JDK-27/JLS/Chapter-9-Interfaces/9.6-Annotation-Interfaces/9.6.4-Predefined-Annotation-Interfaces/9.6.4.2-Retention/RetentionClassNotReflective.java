/*
 * @test
 * @summary JLS 9.6.4.2: an annotation whose retention is CLASS must be
 *          represented in the binary form of the class or interface in which it
 *          appears, but is not available at run time via reflection.
 * @run main RetentionClassNotReflective
 */

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.attribute.RuntimeInvisibleAnnotationsAttribute;
import java.lang.classfile.attribute.RuntimeVisibleAnnotationsAttribute;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class RetentionClassNotReflective {
    @Retention(RetentionPolicy.CLASS)
    @interface ClassOnly {}

    @ClassOnly
    static class C {}

    public static void main(String[] args) throws Exception {
        if (C.class.getAnnotation(ClassOnly.class) != null)
            throw new AssertionError("CLASS annotation visible reflectively");
        Path p = Path.of(RetentionClassNotReflective.class
                .getResource("RetentionClassNotReflective$C.class").toURI());
        ClassModel cm = ClassFile.of().parse(p);
        List<String> invisible = new ArrayList<>();
        List<String> visible = new ArrayList<>();
        cm.forEach(ce -> {
            if (ce instanceof RuntimeInvisibleAnnotationsAttribute a)
                a.annotations().forEach(an -> invisible.add(an.className().stringValue()));
            if (ce instanceof RuntimeVisibleAnnotationsAttribute a)
                a.annotations().forEach(an -> visible.add(an.className().stringValue()));
        });
        if (!invisible.contains("LRetentionClassNotReflective$ClassOnly;"))
            throw new AssertionError("CLASS annotation absent from class file: " + invisible);
        if (!visible.isEmpty())
            throw new AssertionError("unexpected visible annotations: " + visible);
        System.out.println("PASS");
    }
}
