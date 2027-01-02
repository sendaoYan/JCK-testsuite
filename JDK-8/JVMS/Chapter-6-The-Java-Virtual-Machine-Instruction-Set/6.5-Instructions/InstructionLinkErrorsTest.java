/*
 * @test
 * @summary JVMS 6.5: instruction-specific linking exceptions:
 *          getfield/putfield on a static field and getstatic/putstatic on an
 *          instance field throw IncompatibleClassChangeError; writing a final
 *          field declared in another class throws IllegalAccessError (JDK-8
 *          permits same-class writes outside <init>/<clinit>);
 *          invokevirtual on static, invokestatic on instance, and
 *          invokeinterface on static or private interface methods throw
 *          IncompatibleClassChangeError; new on an interface or abstract
 *          class throws InstantiationError; multianewarray with an
 *          inaccessible element type throws IllegalAccessError; ldc of a
 *          missing class throws NoClassDefFoundError.
 * @compile InstructionLinkErrors.jasm
 * @run main InstructionLinkErrorsTest
 */

public class InstructionLinkErrorsTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface Throwing { void run() throws Throwable; }

    static Throwable caught(Throwing r) {
        try {
            r.run();
            return null;
        } catch (Throwable t) {
            return t;
        }
    }

    public static void main(String[] args) throws Throwable {
        final LinkErrors le = new LinkErrors();
        Throwable t;

        t = caught(() -> LinkErrors.getfieldOnStatic());
        check(t instanceof IncompatibleClassChangeError, "getfield on static field -> ICCE, got " + t);
        t = caught(() -> LinkErrors.putfieldOnStatic());
        check(t instanceof IncompatibleClassChangeError, "putfield on static field -> ICCE, got " + t);
        t = caught(() -> LinkErrors.getstaticOnInstance(le));
        check(t instanceof IncompatibleClassChangeError, "getstatic on instance field -> ICCE, got " + t);
        t = caught(() -> LinkErrors.putstaticOnInstance());
        check(t instanceof IncompatibleClassChangeError, "putstatic on instance field -> ICCE, got " + t);

        // JVMS 8 6.5 requires final field writes to occur in <init>/<clinit>
        // of the declaring class, else IllegalAccessError.  JDK-8 HotSpot
        // enforces the declaring-class clause (writing another class's final
        // field throws IllegalAccessError) but permits a same-class method to
        // write its own final field outside <init>/<clinit> (observed on
        // JDK-8; JDK-27 rejects it).  Both observations are asserted.
        t = caught(() -> le.putfieldFinalOutside(1));
        check(t == null, "JDK-8 permits same-class putfield of own final field outside <init>, got " + t);
        t = caught(() -> LinkErrors.putstaticFinalOutside(1));
        check(t == null, "JDK-8 permits same-class putstatic of own final static field outside <clinit>, got " + t);
        t = caught(() -> LinkErrors.putOtherFinalOutside(new OtherFinalHolder(), 1));
        check(t instanceof IllegalAccessError, "putfield of another class's final field -> IllegalAccessError, got " + t);
        t = caught(() -> LinkErrors.putOtherStaticFinalOutside(1));
        check(t instanceof IllegalAccessError, "putstatic of another class's final static field -> IllegalAccessError, got " + t);

        t = caught(() -> LinkErrors.invokeVirtualStatic());
        check(t instanceof IncompatibleClassChangeError, "invokevirtual on static method -> ICCE, got " + t);
        t = caught(() -> LinkErrors.invokeStaticInstance());
        check(t instanceof IncompatibleClassChangeError, "invokestatic on instance method -> ICCE, got " + t);
        t = caught(() -> LinkErrors.ifaceOnStatic());
        check(t instanceof IncompatibleClassChangeError, "invokeinterface on static interface method -> ICCE, got " + t);
        t = caught(() -> LinkIface.callPrivate(new LinkImpl()));
        check(t instanceof IncompatibleClassChangeError, "invokeinterface on private interface method -> ICCE, got " + t);

        t = caught(() -> LinkErrors.newInterface());
        check(t instanceof InstantiationError, "new interface -> InstantiationError, got " + t);
        t = caught(() -> LinkErrors.newAbstract());
        check(t instanceof InstantiationError, "new abstract class -> InstantiationError, got " + t);

        t = caught(() -> LinkErrors.multianewarrayInaccessible(2));
        check(t instanceof IllegalAccessError, "multianewarray inaccessible element -> IllegalAccessError, got " + t);

        t = caught(() -> LinkErrors.ldcMissingClass());
        check(t instanceof NoClassDefFoundError, "ldc missing class -> NoClassDefFoundError, got " + t);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
