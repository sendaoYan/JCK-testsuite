/*
 * @test
 * @summary JLS 9.6.3 (Java SE 8), Example 9.6.3-3: a containing annotation type
 *          TC may itself be a repeatable annotation type with its own
 *          containing annotation type TC'; repeating FooContainer is legal and
 *          the repeated containers are available reflectively.
 * @run main RepeatableContainingTypeItselfRepeatable
 */

import java.lang.annotation.*;

public class RepeatableContainingTypeItselfRepeatable {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Repeatable(FooContainer.class)
    @interface Foo { int value(); }

    @Retention(RetentionPolicy.RUNTIME)
    @Repeatable(FooContainerContainer.class)
    @interface FooContainer { Foo[] value(); }

    @Retention(RetentionPolicy.RUNTIME)
    @interface FooContainerContainer { FooContainer[] value(); }

    @FooContainer({@Foo(1)}) @FooContainer({@Foo(2)})
    static class A {}

    @Foo(3) @Foo(4)
    static class B {}

    public static void main(String[] args) {
        FooContainer[] containers = A.class.getAnnotationsByType(FooContainer.class);
        check(containers.length == 2, "FooContainer repeated twice on A");
        check(containers[0].value()[0].value() == 1 && containers[1].value()[0].value() == 2,
              "container element values preserved");
        Foo[] foos = B.class.getAnnotationsByType(Foo.class);
        check(foos.length == 2 && foos[0].value() == 3 && foos[1].value() == 4,
              "repeated @Foo uses implicit FooContainer");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
