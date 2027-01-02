/*
 * @test
 * @summary JLS 14.12.1 / 14.13.1 / 14.14.1.3 (Java SE 8): a continue statement
 *          causes the loop to re-evaluate its condition (for a do statement the
 *          condition is evaluated after continue); a labeled continue with a
 *          label naming an enclosing loop completes the current iteration of
 *          that loop; break and continue inside do-while transfer control as
 *          specified.
 * @run main ContinueLoopSemantics
 */

public class ContinueLoopSemantics {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) {
        // while: continue re-evaluates the condition.
        int n = 0, sum = 0;
        while (n < 5) {
            n++;
            if (n % 2 == 0)
                continue;
            sum += n;
        }
        check(n == 5 && sum == 9, "while continue re-evaluates condition: sum=" + sum);

        // do-while: continue evaluates the condition after the body.
        int i = 0, doSum = 0;
        do {
            i++;
            if (i % 2 == 0)
                continue;
            doSum += i;
        } while (i < 5);
        check(i == 5 && doSum ==9, "do continue evaluates condition: sum=" + doSum);

        // The condition of do-while is evaluated after a continue that uses
        // the value updated in the body.
        int k = 0, condChecks = 0;
        do {
            k++;
            if (k == 1)
                continue;
        } while (condChecks++ < 100 && k < 2);
        check(k == 2 && condChecks == 2,
                "do condition evaluated after continue: k=" + k + " checks=" + condChecks);

        // Labeled continue transfers to the labeled outer for loop.
        int outerCount = 0;
        outer:
        for (int a = 0; a < 3; a++) {
            inner:
            while (true) {
                outerCount++;
                continue outer;
            }
        }
        check(outerCount == 3, "continue outer restarts outer for: " + outerCount);

        // Labeled continue to inner while.
        int w = 0;
        outer2:
        for (int a = 0; a < 2; a++) {
            int b = 0;
            inner2:
            while (b < 3) {
                b++;
                if (b == 2)
                    continue inner2;
                w++;
            }
        }
        check(w == 4, "continue inner2 skips one iteration per outer: " + w);

        // do-while with break and continue.
        int x = 0, steps = 0;
        do {
            x++;
            if (x == 2)
                continue;
            if (x == 4)
                break;
            steps += x;
        } while (x < 10);
        check(x == 4 && steps == 4, "do-while break/continue: x=" + x + " steps=" + steps);

        // Labeled continue targeting a do statement.
        int d = 0, dCount = 0;
        dloop:
        do {
            d++;
            if (d == 2)
                continue dloop;
            dCount++;
        } while (d < 4);
        check(d == 4 && dCount == 3, "labeled continue on do: d=" + d + " count=" + dCount);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
