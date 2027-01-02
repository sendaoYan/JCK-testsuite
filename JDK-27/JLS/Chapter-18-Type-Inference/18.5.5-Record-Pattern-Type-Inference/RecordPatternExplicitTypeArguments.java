/*
 * @test
 * @summary JLS 18.5.5 / 14.30.1: when a record pattern for a generic record
 *          provides explicit type arguments, the pattern type is that
 *          parameterization and the component pattern variables have the
 *          declared component types; no inference is performed.
 * @run main RecordPatternExplicitTypeArguments
 */

import java.util.function.UnaryOperator;

public class RecordPatternExplicitTypeArguments {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    record Mapper<T>(T in, T out) implements UnaryOperator<T> {
        public T apply(T arg) { return in.equals(arg) ? out : null; }
    }

    public static void main(String[] args) {
        UnaryOperator<CharSequence> op = new Mapper<>("hello", "world");
        if (op instanceof Mapper<CharSequence>(var in, var out)) {
            CharSequence csIn = in;
            CharSequence csOut = out;
            check("hello".contentEquals(csIn) && "world".contentEquals(csOut),
                  "explicit type argument Mapper<CharSequence> binds CharSequence");
        } else {
            throw new AssertionError("no Mapper<CharSequence> match");
        }

        UnaryOperator<? extends CharSequence> op2 = new Mapper<>("aa", "bb");
        if (op2 instanceof Mapper<? extends CharSequence>(var in2, var out2)) {
            CharSequence csIn = in2;
            CharSequence csOut = out2;
            check("aa".contentEquals(csIn) && "bb".contentEquals(csOut),
                  "explicit wildcard type argument binds CharSequence");
        } else {
            throw new AssertionError("no Mapper<? extends CharSequence> match");
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
