/*
 * @test
 * @summary JVMS 3.14: a synchronized method is not implemented with
 *          monitorenter/monitorexit; it is distinguished by ACC_SYNCHRONIZED
 *          (0x0020), which the method invocation instructions check.  The
 *          class file of a static and an instance synchronized method has the
 *          flag set and no monitor opcodes, and the monitor is held while the
 *          method executes.
 * @run main SynchronizedMethodTest
 */

import java.io.InputStream;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.CodeElement;
import java.lang.classfile.Instruction;
import java.lang.classfile.MethodModel;
import java.lang.classfile.Opcode;

public class SynchronizedMethodTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static synchronized boolean staticHoldsClass() {
        return Thread.holdsLock(SynchronizedMethodTest.class);
    }

    static synchronized int staticWork(int x) {
        return x + 1;
    }

    synchronized boolean instanceHoldsThis() {
        return Thread.holdsLock(this);
    }

    synchronized int instanceWork(int x) {
        return x + 2;
    }

    static MethodModel methodOf(ClassModel cm, String name) {
        for (MethodModel mm : cm.methods()) {
            if (mm.methodName().stringValue().equals(name)) return mm;
        }
        throw new AssertionError("method not found: " + name);
    }

    static boolean hasMonitorOpcode(MethodModel mm) {
        for (CodeElement ce : mm.code().orElseThrow()) {
            if (ce instanceof Instruction ins
                    && (ins.opcode() == Opcode.MONITORENTER
                        || ins.opcode() == Opcode.MONITOREXIT)) {
                return true;
            }
        }
        return false;
    }

    public static void main(String[] args) throws Exception {
        byte[] b;
        try (InputStream in = SynchronizedMethodTest.class
                .getResourceAsStream("SynchronizedMethodTest.class")) {
            b = in.readAllBytes();
        }
        ClassModel cm = ClassFile.of().parse(b);

        for (String name : new String[]{"staticWork", "staticHoldsClass",
                                        "instanceWork", "instanceHoldsThis"}) {
            MethodModel mm = methodOf(cm, name);
            check((mm.flags().flagsMask() & 0x0020) != 0,
                    name + " has ACC_SYNCHRONIZED (0x0020)");
            check(!hasMonitorOpcode(mm),
                    name + " uses ACC_SYNCHRONIZED instead of monitorenter/monitorexit");
        }
        MethodModel staticWork = methodOf(cm, "staticWork");
        check((staticWork.flags().flagsMask() & 0x0008) != 0,
                "static synchronized method also has ACC_STATIC");

        // The monitor associated with the class / instance is held during the call.
        check(staticHoldsClass(), "static synchronized method holds the class monitor");
        check(staticWork(1) == 2, "static synchronized method executes normally");
        SynchronizedMethodTest inst = new SynchronizedMethodTest();
        check(inst.instanceHoldsThis(), "instance synchronized method holds this monitor");
        check(inst.instanceWork(1) == 3, "instance synchronized method executes normally");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
