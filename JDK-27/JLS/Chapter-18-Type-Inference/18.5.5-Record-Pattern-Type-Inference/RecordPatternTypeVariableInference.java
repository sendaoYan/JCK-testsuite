/*
 * @test
 * @summary JLS 18.5.5: when the matched type T is a type variable or an
 *          intersection type, inference repeats over each upper bound; a
 *          single upper bound UnaryOperator<? extends CharSequence> and an
 *          intersection bound with a compatible generic interface both infer
 *          CharSequence for the component pattern variables.
 * @run main RecordPatternTypeVariableInference
 */

import java.util.function.UnaryOperator;

public class RecordPatternTypeVariableInference {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface Tag<X> {}

    record Mapper<T>(T in, T out) implements UnaryOperator<T>, Tag<T> {
        public T apply(T arg) { return in.equals(arg) ? out : null; }
    }

    static <T extends UnaryOperator<? extends CharSequence>> void single(T op) {
        if (op instanceof Mapper(var in, var out)) {
            CharSequence csIn = in;
            CharSequence csOut = out;
            check("hello".contentEquals(csIn) && "world".contentEquals(csOut),
                  "type variable upper bound infers CharSequence");
        } else {
            throw new AssertionError("no Mapper match for type variable");
        }
    }

    static <T extends UnaryOperator<? extends CharSequence> & Tag<? extends CharSequence>>
    void intersection(T op) {
        if (op instanceof Mapper(var in, var out)) {
            CharSequence csIn = in;
            CharSequence csOut = out;
            check("foo".contentEquals(csIn) && "bar".contentEquals(csOut),
                  "intersection type upper bounds infer CharSequence");
        } else {
            throw new AssertionError("no Mapper match for intersection");
        }
    }

    public static void main(String[] args) {
        single(new Mapper<>("hello", "world"));
        intersection(new Mapper<>("foo", "bar"));
        System.out.println("PASS (" + passed + " assertions)");
    }
}
