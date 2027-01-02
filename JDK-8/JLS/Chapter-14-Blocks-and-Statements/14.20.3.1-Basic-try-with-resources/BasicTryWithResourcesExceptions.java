/*
 * @test
 * @summary JLS 14.20.3.1 (Java SE 8): in a basic try-with-resources statement,
 *          an exception thrown by close is added to the suppressed exception
 *          list of an exception thrown by the try block; resources are
 *          initialized left to right and initialized resources are closed when
 *          a later initializer fails; when several closes fail after a normal
 *          try block, the exception from the rightmost failing close is primary
 *          and the others are suppressed in right-to-left order; a null
 *          resource is not closed.
 * @run main BasicTryWithResourcesExceptions
 */

import java.util.ArrayList;
import java.util.List;

public class BasicTryWithResourcesExceptions {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    static class Res implements AutoCloseable {
        final String name;
        final RuntimeException toThrow;
        final List<String> log;
        Res(String name, RuntimeException toThrow, List<String> log) {
            this.name = name;
            this.toThrow = toThrow;
            this.log = log;
            log.add("init-" + name);
        }
        public void close() {
            log.add("close-" + name);
            if (toThrow != null) throw toThrow;
        }
    }

    static Res fail(String name, RuntimeException e, List<String> log) {
        log.add("fail-" + name);
        throw e;
    }

    public static void main(String[] args) {
        // Body throws E1, close throws E2: E1 is primary, E2 is suppressed.
        RuntimeException e1 = new RuntimeException("E1");
        RuntimeException e2 = new RuntimeException("E2");
        List<String> log = new ArrayList<>();
        boolean normal = true;
        try {
            try (Res r = new Res("r", e2, log)) {
                throw e1;
            }
        } catch (RuntimeException e) {
            normal = false;
            check(e == e1, "body exception is primary");
            check(e.getSuppressed().length == 1 && e.getSuppressed()[0] == e2,
                    "close exception is suppressed by body exception");
        }
        check(!normal, "try-with-resources did not complete normally");

        // First resource initializer fails: second is not initialized and no
        // resource is closed.
        log.clear();
        RuntimeException ea = new RuntimeException("Ea");
        normal = true;
        try {
            try (Res a = fail("a", ea, log); Res b = new Res("b", null, log)) {
            }
        } catch (RuntimeException e) {
            normal = false;
            check(e == ea, "initializer exception propagates");
            check(log.toString().equals("[fail-a]"),
                    "second resource not initialized and no close when first init fails: " + log);
        }
        check(!normal, "first initializer failure propagated");

        // Second resource initializer fails: first resource is closed, second
        // is not initialized.
        log.clear();
        RuntimeException eb = new RuntimeException("Eb");
        normal = true;
        try {
            try (Res a = new Res("a", null, log); Res b = fail("b", eb, log)) {
            }
        } catch (RuntimeException e) {
            normal = false;
            check(e == eb, "second initializer exception propagates");
            check(log.toString().equals("[init-a, fail-b, close-a]"),
                    "first resource closed when second init fails: " + log);
        }
        check(!normal, "second initializer failure propagated");

        // Normal try block, both closes throw: rightmost close exception is
        // primary, leftmost is suppressed.
        log.clear();
        RuntimeException eaClose = new RuntimeException("a-close");
        RuntimeException ebClose = new RuntimeException("b-close");
        normal = true;
        try {
            try (Res a = new Res("a", eaClose, log); Res b = new Res("b", ebClose, log)) {
            }
        } catch (RuntimeException e) {
            normal = false;
            check(e == ebClose, "rightmost close exception is primary");
            check(e.getSuppressed().length == 1 && e.getSuppressed()[0] == eaClose,
                    "leftmost close exception is suppressed");
            check(log.toString().equals("[init-a, init-b, close-b, close-a]"),
                    "resources closed in reverse order: " + log);
        }
        check(!normal, "closing exception propagated");

        // Body throws and both closes throw: body exception is primary and
        // close exceptions are suppressed right-to-left.
        log.clear();
        RuntimeException bodyExc = new RuntimeException("body");
        normal = true;
        try {
            try (Res a = new Res("a", eaClose, log); Res b = new Res("b", ebClose, log)) {
                throw bodyExc;
            }
        } catch (RuntimeException e) {
            normal = false;
            check(e == bodyExc, "body exception remains primary");
            check(e.getSuppressed().length == 2
                    && e.getSuppressed()[0] == ebClose
                    && e.getSuppressed()[1] == eaClose,
                    "close exceptions suppressed right-to-left");
        }
        check(!normal, "body exception propagated");

        // A null resource is not closed.
        log.clear();
        try (Res n = null) {
        }
        check(log.isEmpty(), "null resource is not closed");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
