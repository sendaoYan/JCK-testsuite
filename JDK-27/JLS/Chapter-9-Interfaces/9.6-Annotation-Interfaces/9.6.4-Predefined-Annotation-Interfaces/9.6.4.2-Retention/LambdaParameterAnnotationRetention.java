/*
 * @test
 * @summary JLS 9.6.4.2: an annotation on the declaration of a formal parameter
 *          of a lambda expression is never retained in the binary
 *          representation, while an annotation on the type of such a parameter
 *          is retained when its annotation interface has a suitable retention
 *          policy.
 * @run main LambdaParameterAnnotationRetention
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.MethodModel;
import java.lang.classfile.attribute.RuntimeInvisibleAnnotationsAttribute;
import java.lang.classfile.attribute.RuntimeVisibleAnnotationsAttribute;
import java.lang.classfile.attribute.RuntimeVisibleTypeAnnotationsAttribute;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class LambdaParameterAnnotationRetention {
    @Target(ElementType.PARAMETER)
    @Retention(RetentionPolicy.RUNTIME)
    @interface LambdaParamDecl {}

    @Target(ElementType.TYPE_USE)
    @Retention(RetentionPolicy.RUNTIME)
    @interface LambdaParamType {}

    static class Holder {
        Consumer<String> a = (@LambdaParamDecl String p) -> {};
        Consumer<String> b = (@LambdaParamType String p) -> {};
    }

    public static void main(String[] args) throws Exception {
        Path p = Path.of(LambdaParameterAnnotationRetention.class
                .getResource("LambdaParameterAnnotationRetention$Holder.class").toURI());
        ClassModel cm = ClassFile.of().parse(p);
        List<String> typeAnns = new ArrayList<>();
        List<String> declAnns = new ArrayList<>();
        for (MethodModel mm : cm.methods()) {
            mm.forEach(me -> {
                if (me instanceof RuntimeVisibleAnnotationsAttribute a)
                    a.annotations().forEach(an -> declAnns.add(an.className().stringValue()));
                if (me instanceof RuntimeInvisibleAnnotationsAttribute a)
                    a.annotations().forEach(an -> declAnns.add(an.className().stringValue()));
                if (me instanceof RuntimeVisibleTypeAnnotationsAttribute a)
                    a.annotations().forEach(ta -> typeAnns.add(ta.annotation().className().stringValue()));
            });
            mm.code().ifPresent(code -> code.forEach(c -> {
                if (c instanceof RuntimeVisibleTypeAnnotationsAttribute a)
                    a.annotations().forEach(ta -> typeAnns.add(ta.annotation().className().stringValue()));
            }));
        }
        if (!typeAnns.contains("LLambdaParameterAnnotationRetention$LambdaParamType;"))
            throw new AssertionError("lambda parameter type annotation not retained: " + typeAnns);
        if (typeAnns.size() != 1)
            throw new AssertionError("unexpected type annotations: " + typeAnns);
        if (declAnns.contains("LLambdaParameterAnnotationRetention$LambdaParamDecl;"))
            throw new AssertionError("lambda parameter declaration annotation retained: " + declAnns);
        System.out.println("PASS");
    }
}
