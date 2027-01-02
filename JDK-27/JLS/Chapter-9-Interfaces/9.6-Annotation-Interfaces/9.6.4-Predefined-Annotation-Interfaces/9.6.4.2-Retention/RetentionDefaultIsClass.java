/*
 * @test
 * @summary JLS 9.6.4.2: if an annotation interface has no Retention
 *          meta-annotation, a compiler must treat it as if it had
 *          Retention(RetentionPolicy.CLASS), so it is present in the binary
 *          form but not available reflectively.
 * @run main RetentionDefaultIsClass
 */

import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.attribute.RuntimeInvisibleAnnotationsAttribute;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class RetentionDefaultIsClass {
    @interface DefaultOnly {}

    @DefaultOnly
    static class D {}

    public static void main(String[] args) throws Exception {
        if (D.class.getAnnotation(DefaultOnly.class) != null)
            throw new AssertionError("default-retention annotation visible reflectively");
        Path p = Path.of(RetentionDefaultIsClass.class
                .getResource("RetentionDefaultIsClass$D.class").toURI());
        ClassModel cm = ClassFile.of().parse(p);
        List<String> invisible = new ArrayList<>();
        cm.forEach(ce -> {
            if (ce instanceof RuntimeInvisibleAnnotationsAttribute a)
                a.annotations().forEach(an -> invisible.add(an.className().stringValue()));
        });
        if (!invisible.contains("LRetentionDefaultIsClass$DefaultOnly;"))
            throw new AssertionError("default-retention annotation absent from class file: "
                    + invisible);
        System.out.println("PASS");
    }
}
