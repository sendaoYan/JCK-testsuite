/*
 * @test
 * @summary JLS 14.22: a while or do statement with a reachable break can
 *          complete normally; a catch block for a checked exception thrown in
 *          the try block and a catch block for an unchecked exception are
 *          reachable.
 * @run main ReachabilityPositive
 */

import java.io.IOException;

public class ReachabilityPositive {
    static void whileBreakReachable() {
        while (true) {
            break;
        }
        int after = 1;
        if (after != 1) throw new AssertionError("while break");
    }

    static void doBreakReachable() {
        do {
            break;
        } while (true);
        int after = 2;
        if (after != 2) throw new AssertionError("do break");
    }

    static void catchReachable() {
        try {
            throw new IOException("io");
        } catch (IOException e) {
            if (!"io".equals(e.getMessage())) throw new AssertionError("io message");
        }
    }

    static void uncheckedCatchReachable() {
        try {
        } catch (RuntimeException e) {
            throw new AssertionError("should not happen");
        }
    }

    public static void main(String[] args) {
        whileBreakReachable();
        doBreakReachable();
        catchReachable();
        uncheckedCatchReachable();
        System.out.println("PASS");
    }
}
