/*
 * @test
 * @summary JVMS 2.6: a new frame with its own local variables and operand stack
 *          is created for each invocation and destroyed on completion.  A
 *          recursive method observes its own local variable unchanged after
 *          nested calls; an expression evaluated around a nested call keeps its
 *          partial operand-stack value; StackWalker sees one frame per active
 *          invocation with alternating methods; an exception unwinding through
 *          the frames leaves each caller's local variable intact, and the
 *          frames are gone once the invocation completes.
 * @run main FrameIsolationTest
 */

import java.lang.StackWalker.StackFrame;
import java.util.List;
import java.util.stream.Collectors;

public class FrameIsolationTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int f(int depth) {
        int local = depth * 10;
        if (depth == 0) return 0;
        int r = f(depth - 1);
        return local == depth * 10 ? r + 1 : -1;
    }

    // The caller pushes `local` on its operand stack before the nested call;
    // the callee's frame has its own operand stack, so the value survives.
    static int nested(int depth) {
        int local = depth * 10;
        if (depth == 0) return local;
        return local + nested(depth - 1);
    }

    static int recA(int depth) {
        int local = depth * 10;
        if (depth == 0) return inspectFrames();
        int r = recB(depth - 1);
        return local == depth * 10 ? r : -1;
    }

    static int recB(int depth) {
        int local = depth * 10;
        if (depth == 0) return inspectFrames();
        int r = recA(depth - 1);
        return local == depth * 10 ? r : -1;
    }

    static int inspectFrames() {
        List<String> names = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE).walk(s ->
                s.map(StackFrame::getMethodName).collect(Collectors.toList()));
        // Frames from innermost: inspectFrames, recA, recB, recA, recB, recA, main
        check(names.size() >= 7, "at least 7 frames visible (got " + names + ")");
        check(names.get(0).equals("inspectFrames"), "innermost frame is inspectFrames");
        check(names.subList(1, 6).equals(List.of("recA", "recB", "recA", "recB", "recA")),
                "one distinct frame per recursive invocation (got " + names + ")");
        List<Class<?>> classes = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE).walk(s ->
                s.limit(6).map(StackFrame::getDeclaringClass).collect(Collectors.toList()));
        check(classes.stream().allMatch(c -> c == FrameIsolationTest.class),
                "all recursive frames belong to FrameIsolationTest");
        return 1;
    }

    static int unwind(int depth) {
        int local = depth * 10;
        if (depth == 0) throw new RuntimeException("boom");
        try {
            return unwind(depth - 1);
        } catch (RuntimeException e) {
            if (local != depth * 10) return -1;
            if (depth == 1) return 1;
            throw e;
        }
    }

    static boolean framePresent(String method) {
        return StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE).walk(s ->
                s.anyMatch(fr -> fr.getMethodName().equals(method)));
    }

    public static void main(String[] args) {
        check(f(10) == 10, "each recursive frame keeps its own local variable");
        check(nested(5) == 150, "each frame keeps its own operand stack value");

        check(recA(4) == 1, "StackWalker observes alternating distinct frames");

        check(unwind(5) == 1,
                "local variable survives an exception unwinding through nested frames");

        check(!framePresent("f"), "f frames are destroyed after completion");
        check(!framePresent("unwind"), "unwind frames are destroyed after completion");
        check(framePresent("main"), "current frame is main");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
