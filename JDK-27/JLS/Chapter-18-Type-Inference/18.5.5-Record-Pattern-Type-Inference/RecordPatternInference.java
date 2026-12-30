/*
 * @test
 * @summary JLS 18.5.5: when a record pattern for a generic record class omits
 *          its type arguments, the pattern variables' types are inferred from
 *          the matched type. Reproduces Example 18.5.5-1, where the binding
 *          variables are inferred as CharSequence.
 * @run main RecordPatternInference
 */

import java.util.function.UnaryOperator;

public class RecordPatternInference {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    record Mapper<T>(T in, T out) implements UnaryOperator<T> {
        public T apply(T arg) { return in.equals(arg) ? out : null; }
    }

    public static void main(String[] args) {
        // JLS 18.5.5 Example 18.5.5-1: match a generic record pattern with
        // omitted type arguments against UnaryOperator<? extends CharSequence>.
        // The binding variables in/out are inferred as CharSequence.
        UnaryOperator<? extends CharSequence> op = new Mapper<>("hello", "world");
        if (op instanceof Mapper(var in, var out)) {
            CharSequence csIn = in;    // in  is inferred as CharSequence
            CharSequence csOut = out;  // out is inferred as CharSequence
            check("hello".contentEquals(csIn) && "world".contentEquals(csOut),
                  "record pattern infers CharSequence bindings");
        } else {
            throw new AssertionError("no Mapper match");
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
