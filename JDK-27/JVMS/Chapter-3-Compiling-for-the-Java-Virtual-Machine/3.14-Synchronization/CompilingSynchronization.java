/*
 * @test
 * @summary JVMS 3.14: a synchronized block compiles to monitorenter/monitorexit,
 *          and the monitor is released on both normal and abrupt (exception)
 *          completion, so another thread can acquire it afterwards.
 * @run main CompilingSynchronization
 */

import java.io.InputStream;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.CodeElement;
import java.lang.classfile.CodeModel;
import java.lang.classfile.Instruction;
import java.lang.classfile.MethodModel;
import java.lang.classfile.Opcode;

public class CompilingSynchronization {
    static final Object lock = new Object();
    static int counter = 0;
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static void checkMonitorOpcodes() throws Exception {
        byte[] b;
        try (InputStream in = CompilingSynchronization.class
                .getResourceAsStream("CompilingSynchronization.class")) {
            b = in.readAllBytes();
        }
        ClassModel cm = ClassFile.of().parse(b);
        boolean enter = false, exit = false;
        for (MethodModel mm : cm.methods()) {
            if (!mm.methodName().stringValue().equals("main")) continue;
            CodeModel code = mm.code().orElseThrow();
            for (CodeElement ce : code) {
                if (ce instanceof Instruction ins) {
                    if (ins.opcode() == Opcode.MONITORENTER) enter = true;
                    if (ins.opcode() == Opcode.MONITOREXIT) exit = true;
                }
            }
        }
        check(enter, "synchronized block emits monitorenter");
        check(exit, "synchronized block emits monitorexit");
    }

    public static void main(String[] args) throws Exception {
        checkMonitorOpcodes();

        // normal completion releases the monitor
        synchronized (lock) { counter++; }
        check(counter == 1, "normal synchronized block ran");

        // abrupt completion also releases the monitor
        try {
            synchronized (lock) {
                counter++;
                throw new RuntimeException();
            }
        } catch (RuntimeException e) { }
        check(counter == 2, "abrupt synchronized block ran");
        check(!Thread.holdsLock(lock), "monitor released after abrupt exit");

        // If the monitor had not been released, another thread could not acquire
        // it.  The joiner is a daemon so a leaked monitor fails fast instead of
        // hanging the JVM.
        final boolean[] acquired = { false };
        Thread t = new Thread(() -> {
            synchronized (lock) { acquired[0] = true; }
        });
        t.setDaemon(true);
        t.start();
        t.join(2000);
        check(!t.isAlive(), "another thread acquired the monitor after abrupt exit");
        check(acquired[0], "another thread completed its synchronized block");

        // The main thread can also re-acquire the monitor.
        synchronized (lock) { counter++; }
        check(counter == 3, "monitor acquired again after release");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
