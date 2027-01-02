/*
 * @test
 * @summary JLS 9.6.3 (Java SE 8): when all six conditions for a containing
 *          annotation type hold (value() returns T[], other elements have
 *          defaults, compatible retention and target, matching Documented and
 *          Inherited), the repeatable annotation and its implicit container
 *          compile and work reflectively.
 * @run main RepeatableContainerConditionsSatisfied
 */

import java.lang.annotation.*;

public class RepeatableContainerConditionsSatisfied {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    @Documented @Inherited @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    @Repeatable(TagContainer.class)
    @interface Tag { String value(); }

    @Documented @Inherited @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    @interface TagContainer {
        Tag[] value();
        int extra() default 7;
    }

    @Tag("a") @Tag("b")
    static class C {}

    public static void main(String[] args) {
        Tag[] tags = C.class.getAnnotationsByType(Tag.class);
        check(tags.length == 2 && tags[0].value().equals("a") && tags[1].value().equals("b"),
              "repeated annotations via implicit container");
        TagContainer container = C.class.getAnnotation(TagContainer.class);
        check(container != null && container.extra() == 7,
              "implicit container supplies default for extra element");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
