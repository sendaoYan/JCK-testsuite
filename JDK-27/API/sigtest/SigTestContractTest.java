/*
 * @test
 * @summary SigTest contract: the full public API signature of ~10 core
 *          java.* classes (class modifiers, generic superclass/interfaces,
 *          public/protected fields incl. ConstantValue, public/protected
 *          methods incl. generics/throws, constructors, and serialVersionUID
 *          for Serializable classes) must match an embedded golden record.
 *          The engine is strict in both directions, so a JDK that adds a
 *          public/protected member to a standard class is reported as an
 *          "extra member" (the core value of a signature test).
 * @library /lib
 * @run main SigTestContractTest
 */

import java.util.List;
import sigtool.GoldenSignatures;
import sigtool.SigTestEngine;

public class SigTestContractTest {

    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError(msg);
        }
        passed++;
    }

    /**
     * Verify a (possibly mutated) golden section against a class and require
     * the engine to report at least one difference containing {@code needle}.
     */
    static void checkDiff(Class<?> c, String golden, String needle, String msg) {
        List<String> diffs = SigTestEngine.verify(c, golden);
        check(!diffs.isEmpty(), msg + ": engine must report a difference");
        boolean found = false;
        for (String d : diffs) {
            if (d.contains(needle)) {
                found = true;
                break;
            }
        }
        check(found, msg + ": expected a diff containing \"" + needle
                + "\" but got " + diffs);
    }

    // A small local sample used only to exercise the engine mechanics
    // (generics, throws, constants, protected members, extra/missing
    // members, serialVersionUID) on a class we fully control.
    public static class Sample implements java.io.Serializable, Comparable<Sample> {
        private static final long serialVersionUID = 123456789L;
        public static final int LIMIT = 42;
        public int value;

        public Sample() {
            value = 0;
        }

        protected Sample(int v) {
            value = v;
        }

        public String describe(int n) throws IllegalArgumentException {
            if (n < 0) {
                throw new IllegalArgumentException();
            }
            return "v=" + n;
        }

        protected int hidden() {
            return value;
        }

        public <T> T identity(T t) {
            return t;
        }

        public int compareTo(Sample o) {
            return Integer.compare(value, o.value);
        }
    }

    static void testGoldenMatches() {
        for (String cn : GoldenSignatures.CLASS_NAMES) {
            Class<?> c;
            try {
                c = Class.forName(cn);
            } catch (ClassNotFoundException e) {
                throw new AssertionError("class not found: " + cn, e);
            }
            String golden = SigTestEngine.section(GoldenSignatures.TEXT, cn);
            List<String> diffs = SigTestEngine.verify(c, golden);
            check(diffs.isEmpty(), cn + ": public API differs from golden: " + diffs);
        }
    }

    static void testLocalSampleSelfMatch() {
        String golden = SigTestEngine.dump(Sample.class);
        check(SigTestEngine.verify(Sample.class, golden).isEmpty(),
                "self-derived golden for Sample must match");
    }

    static void testLocalSampleNegatives() {
        String golden = SigTestEngine.dump(Sample.class);

        // The key SigTest value: a member present on the class but absent from
        // the reference is reported as "extra" (simulates a JDK that silently
        // added a public/protected member to a standard class).
        String noField = golden.replace("F|public|int|value|@instance\n", "");
        checkDiff(Sample.class, noField, "extra field: value", "extra public field");

        String noMethod = golden.replace(
                "M|public|java.lang.String|describe|int|java.lang.IllegalArgumentException\n", "");
        checkDiff(Sample.class, noMethod, "extra method: describe(int)", "extra public method");

        String noCtor = golden.replace("R|public|Sample||\n", "");
        checkDiff(Sample.class, noCtor, "extra constructor: Sample()", "extra public constructor");

        // The opposite direction: a reference member missing from the class.
        String extraMethod = golden + "M|public|int|definitelyNotReal||\n";
        checkDiff(Sample.class, extraMethod, "missing method: definitelyNotReal()",
                "missing method");

        // serialVersionUID must match the golden value.
        checkDiff(Sample.class, golden.replace("suid|123456789", "suid|999"),
                "serialVersionUID differs", "suid drift");

        // ConstantValue is pinned for portable static final constants.
        checkDiff(Sample.class, golden.replace("F|public static final|int|LIMIT|42",
                        "F|public static final|int|LIMIT|43"),
                "field constant differs for LIMIT", "constant value drift");

        // Generics / return type.
        checkDiff(Sample.class, golden.replace(
                        "M|public|java.lang.String|describe|int|java.lang.IllegalArgumentException",
                        "M|public|int|describe|int|java.lang.IllegalArgumentException"),
                "method return type differs for describe(int)", "return type drift");

        // Throws clause.
        checkDiff(Sample.class, golden.replace(
                        "M|public|java.lang.String|describe|int|java.lang.IllegalArgumentException",
                        "M|public|java.lang.String|describe|int|"),
                "method throws differ for describe(int)", "throws drift");

        // Inheritance chain.
        checkDiff(Sample.class, golden.replace("super|java.lang.Object", "super|java.lang.Number"),
                "superclass differs", "superclass drift");

        // Protected members are part of the public API surface.
        String noProtectedMethod = golden.replace("M|protected|int|hidden||\n", "");
        checkDiff(Sample.class, noProtectedMethod, "extra method: hidden()",
                "protected method is checked");

        String noProtectedCtor = golden.replace("R|protected|Sample|int|\n", "");
        checkDiff(Sample.class, noProtectedCtor, "extra constructor: Sample(int)",
                "protected constructor is checked");
    }

    static void testStandardApiNegatives() {
        String str = SigTestEngine.section(GoldenSignatures.TEXT, "java.lang.String");

        // Dropping a real method from the reference makes the real method an
        // "extra" member -> exactly what a signature gate must flag.
        String noIntern = str.replace("M|public native|java.lang.String|intern||\n", "");
        checkDiff(String.class, noIntern, "extra method: intern()",
                "String extra public method");

        String badSuid = str.replace("suid|-6849794470754667710", "suid|-1");
        checkDiff(String.class, badSuid, "serialVersionUID differs",
                "String serialVersionUID drift");

        String badThrows = str.replace(
                "M|public|byte[]|getBytes|java.lang.String|java.io.UnsupportedEncodingException",
                "M|public|byte[]|getBytes|java.lang.String|");
        checkDiff(String.class, badThrows, "method throws differ for getBytes(java.lang.String)",
                "String throws drift");

        String integer = SigTestEngine.section(GoldenSignatures.TEXT, "java.lang.Integer");
        String badConst = integer.replace("F|public static final|int|MIN_VALUE|-2147483648",
                "F|public static final|int|MIN_VALUE|-2147483647");
        checkDiff(Integer.class, badConst, "field constant differs for MIN_VALUE",
                "Integer ConstantValue drift");

        String noIfc = integer.replace("implements|java.lang.constant.Constable\n", "");
        checkDiff(Integer.class, noIfc, "extra interface: java.lang.constant.Constable",
                "Integer missing interface");
    }

    public static void main(String[] args) {
        testGoldenMatches();
        testLocalSampleSelfMatch();
        testLocalSampleNegatives();
        testStandardApiNegatives();
        System.out.println("PASS (" + passed + " assertions)");
    }
}
