/*
 * @test
 * @summary JLS 9.7.3 (Example 9.7.3-1): a single-element annotation is legal
 *          for an annotation interface with multiple elements if one element
 *          is named value and all others have defaults; array-valued, Class
 *          wildcard, nested annotation, and enum values are all supported.
 * @run main SingleElementAnnotationForms
 */

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

public class SingleElementAnnotationForms {
    interface Formatter {}
    static class GorgeousFormatter implements Formatter {}

    @Retention(RetentionPolicy.RUNTIME)
    @interface Endorsers {
        String[] value();
    }

    @Retention(RetentionPolicy.RUNTIME)
    @interface PrettyPrinter {
        Class<? extends Formatter> value();
    }

    @Retention(RetentionPolicy.RUNTIME)
    @interface Name {
        String first();
        String last();
    }

    @Retention(RetentionPolicy.RUNTIME)
    @interface Author {
        Name value();
    }

    @Retention(RetentionPolicy.RUNTIME)
    @interface Quality {
        enum Level { BAD, INDIFFERENT, GOOD }
        Level value();
    }

    @Retention(RetentionPolicy.RUNTIME)
    @interface Multi {
        int value();
        String other() default "default-other";
    }

    @Endorsers({"Children", "Unscrupulous dentists"})
    static class Lollipop {}

    @Endorsers("Epicurus")
    static class Pleasure {}

    @PrettyPrinter(GorgeousFormatter.class)
    static class Petunia {}

    @Author(@Name(first = "Joe", last = "Hacker"))
    static class BitTwiddle {}

    @Quality(Quality.Level.GOOD)
    static class Karma {}

    @Multi(1)
    static class MultiUse {}

    public static void main(String[] args) {
        String[] l = Lollipop.class.getAnnotation(Endorsers.class).value();
        if (l.length != 2 || !"Children".equals(l[0])
                || !"Unscrupulous dentists".equals(l[1]))
            throw new AssertionError("Lollipop: " + java.util.Arrays.toString(l));

        String[] p = Pleasure.class.getAnnotation(Endorsers.class).value();
        if (p.length != 1 || !"Epicurus".equals(p[0]))
            throw new AssertionError("Pleasure: " + java.util.Arrays.toString(p));

        if (Petunia.class.getAnnotation(PrettyPrinter.class).value()
                != GorgeousFormatter.class)
            throw new AssertionError("Petunia value");

        Name n = BitTwiddle.class.getAnnotation(Author.class).value();
        if (!"Joe".equals(n.first()) || !"Hacker".equals(n.last()))
            throw new AssertionError("BitTwiddle name");

        if (Karma.class.getAnnotation(Quality.class).value() != Quality.Level.GOOD)
            throw new AssertionError("Karma level");

        Multi m = MultiUse.class.getAnnotation(Multi.class);
        if (m.value() != 1 || !"default-other".equals(m.other()))
            throw new AssertionError("Multi: " + m.value() + " " + m.other());

        System.out.println("PASS");
    }
}
