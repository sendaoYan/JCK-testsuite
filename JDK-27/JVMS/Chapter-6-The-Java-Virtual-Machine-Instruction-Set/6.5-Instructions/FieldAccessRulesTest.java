/*
 * @test
 * @summary JVMS 6.5: field access rules.  putfield to byte/char/short/boolean
 *          truncates (300 -> 44, 7 -> true, 0x10041 -> 'A', 0x10002 -> 2);
 *          final fields may be written only in <init>/<clinit> of the
 *          declaring class (IllegalAccessError otherwise) and the legal
 *          writes succeed; getfield/putfield on null throw NPE; getfield/
 *          putfield naming a static field and getstatic/putstatic naming an
 *          instance field throw IncompatibleClassChangeError; getstatic
 *          triggers class initialization exactly once.
 * @compile FieldAccessRules.jasm
 * @run main FieldAccessRulesTest
 */

public class FieldAccessRulesTest {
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
        FieldHolder h = new FieldHolder();
        check(h.getFinal() == 7, "putfield final in <init> succeeds");
        check(FieldHolder.class.getField("sfin").getInt(null) == 9,
              "putstatic final in <clinit> succeeds");

        FieldAccessRules.setByte(h, 300);
        check(FieldAccessRules.getByte(h) == 44, "byte field truncates 300 to 44");
        FieldAccessRules.setBoolean(h, 7);
        check(FieldAccessRules.getBoolean(h) == 1, "boolean field keeps value & 1");
        FieldAccessRules.setChar(h, 0x10041);
        check(FieldAccessRules.getChar(h) == 'A', "char field truncates to low 16 bits");
        FieldAccessRules.setShort(h, 0x10002);
        check(FieldAccessRules.getShort(h) == 2, "short field truncates to low 16 bits");

        Throwable t = caught(() -> h.setFinalOutside(1));
        check(t instanceof IllegalAccessError, "putfield final outside <init> -> IllegalAccessError, got " + t);

        t = caught(() -> FieldHolder.setStaticFinalOutside(1));
        check(t instanceof IllegalAccessError, "putstatic final outside <clinit> -> IllegalAccessError, got " + t);

        t = caught(() -> FieldAccessRules.nullGet(null));
        check(t instanceof NullPointerException, "getfield null -> NPE, got " + t);

        t = caught(() -> FieldAccessRules.nullPut(null, 1));
        check(t instanceof NullPointerException, "putfield null -> NPE, got " + t);

        t = caught(() -> FieldAccessRules.getFieldOnStatic(h));
        check(t instanceof IncompatibleClassChangeError, "getfield on static field -> ICCE, got " + t);

        t = caught(() -> FieldAccessRules.putFieldOnStatic(h, 1));
        check(t instanceof IncompatibleClassChangeError, "putfield on static field -> ICCE, got " + t);

        t = caught(() -> FieldAccessRules.getStaticOnInstance());
        check(t instanceof IncompatibleClassChangeError, "getstatic on instance field -> ICCE, got " + t);

        t = caught(() -> FieldAccessRules.putStaticOnInstance(1));
        check(t instanceof IncompatibleClassChangeError, "putstatic on instance field -> ICCE, got " + t);

        // First getstatic triggers InitHolder's <clinit>, which sets v=42 and
        // clinitCount=1; later accesses must not re-run it.
        check(FieldAccessRules.initValueAfterGet() == 42,
              "first getstatic sees value set by <clinit>");
        check(FieldAccessRules.initCount() == 1, "clinit ran exactly once");
        check(FieldAccessRules.initValueAfterGet() == 42, "second getstatic sees same value");
        check(FieldAccessRules.initCount() == 1, "clinit still ran exactly once");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
