/*
 * Reusable "SigTest" engine: verify that the full public API signature of a
 * class matches a golden signature description.
 *
 * The golden description is a plain-text record produced by
 * {@link #dump(Class)} (and normally kept in a companion resource such as
 * {@code sigtool.GoldenSignatures}). For a class it records:
 *
 *   - class modifiers (public/final/abstract/interface/enum/...)
 *   - the generic superclass and the (sorted) set of generic interfaces
 *   - the serialVersionUID of every Serializable class (read via
 *     ObjectStreamClass so no setAccessible is needed and the value is the
 *     declared SUID, or the computed one when the class does not declare one)
 *   - every declared public/protected field, with its modifiers, generic type
 *     and constant value (portable literals are pinned, object constants are
 *     only checked for non-null, and a small set of platform-dependent
 *     constants such as java.io.File.separatorChar are compared by type only)
 *   - every declared public/protected method, with modifiers, generic return
 *     type, generic parameter types and the (sorted) erased exception types
 *   - every declared public/protected constructor, with modifiers, generic
 *     parameter types and the (sorted) erased exception types
 *
 * Synthetic and bridge members are ignored: they are compiler artifacts, not
 * source-level public API. private / package-private members are not part of
 * the public API and are ignored too.
 *
 * The engine is deliberately strict in both directions: a member present in
 * the golden record but absent from the class ("missing") and a member present
 * on the class but absent from the golden record ("extra") are both reported.
 * The "extra" direction is the key value of a signature test: it detects a JDK
 * that silently added a public/protected member to a standard class.
 */
package sigtool;

import java.io.ObjectStreamClass;
import java.io.Serializable;
import java.lang.reflect.Constructor;
import java.lang.reflect.Executable;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

public final class SigTestEngine {

    private SigTestEngine() {
    }

    /**
     * Public/protected fields whose constant value is platform- or
     * runtime-dependent. Their value is NOT pinned; only modifiers, type and
     * name are compared. (java.io.File.separatorChar / pathSeparatorChar are
     * read from the platform FileSystem and differ between Linux and Windows.)
     */
    private static final Set<String> PLATFORM_VARIABLE_CONSTANTS = Set.of(
            "java.io.File.separator",
            "java.io.File.separatorChar",
            "java.io.File.pathSeparator",
            "java.io.File.pathSeparatorChar");

    // ------------------------------------------------------------------
    // Public entry points
    // ------------------------------------------------------------------

    /**
     * Extract the golden section for {@code className} from a multi-class
     * golden blob (sections are introduced by a {@code "## <name>"} line).
     */
    public static String section(String golden, String className) {
        String header = "## " + className;
        String[] lines = golden.split("\n", -1);
        StringBuilder sb = new StringBuilder();
        boolean in = false;
        for (String line : lines) {
            if (line.startsWith("## ")) {
                if (in) {
                    break;
                }
                if (line.equals(header)) {
                    in = true;
                }
                continue;
            }
            if (in) {
                sb.append(line).append('\n');
            }
        }
        if (!in) {
            throw new IllegalArgumentException("no golden section for " + className);
        }
        return sb.toString();
    }

    /**
     * Compare the full public API of {@code c} against {@code goldenSection}.
     * Returns a list of human-readable differences; empty means the signatures
     * match exactly.
     */
    public static List<String> verify(Class<?> c, String goldenSection) {
        Model expected = parse(goldenSection);
        List<String> diffs = new ArrayList<>();

        String actMods = classMods(c);
        if (!expected.classMods.equals(actMods)) {
            diffs.add("class modifiers differ: expected [" + expected.classMods
                    + "], got [" + actMods + "]");
        }

        String actSuper = c.getGenericSuperclass() == null
                ? "none" : c.getGenericSuperclass().getTypeName();
        if (!expected.superType.equals(actSuper)) {
            diffs.add("superclass differs: expected " + expected.superType
                    + ", got " + actSuper);
        }

        SortedSet<String> actIfaces = new TreeSet<>();
        for (Type t : c.getGenericInterfaces()) {
            actIfaces.add(t.getTypeName());
        }
        for (String i : expected.ifaces) {
            if (!actIfaces.contains(i)) {
                diffs.add("missing interface: " + i);
            }
        }
        for (String i : actIfaces) {
            if (!expected.ifaces.contains(i)) {
                diffs.add("extra interface: " + i);
            }
        }

        boolean actSer = Serializable.class.isAssignableFrom(c);
        if (expected.suid != null) {
            if (!actSer) {
                diffs.add("golden declares serialVersionUID but " + c.getName()
                        + " is not Serializable");
            } else {
                long actSuid = ObjectStreamClass.lookup(c).getSerialVersionUID();
                if (expected.suid.longValue() != actSuid) {
                    diffs.add("serialVersionUID differs: expected " + expected.suid
                            + ", got " + actSuid);
                }
            }
        } else if (actSer) {
            diffs.add(c.getName() + " is Serializable but golden has no suid entry");
        }

        verifyFields(c, expected, diffs);
        verifyMethods(c, expected, diffs);
        verifyConstructors(c, expected, diffs);

        return diffs;
    }

    /**
     * Assert that the full public API of {@code c} matches {@code goldenSection}.
     * Throws {@link AssertionError} listing every difference when it does not.
     */
    public static void check(Class<?> c, String goldenSection) {
        List<String> diffs = verify(c, goldenSection);
        if (!diffs.isEmpty()) {
            throw new AssertionError("signature mismatch for " + c.getName()
                    + ":\n  - " + String.join("\n  - ", diffs));
        }
    }

    // ------------------------------------------------------------------
    // Golden serialization (used by the generator and by verify)
    // ------------------------------------------------------------------

    /** Serialize the full public API signature of {@code c}. */
    public static String dump(Class<?> c) {
        StringBuilder sb = new StringBuilder();
        sb.append("## ").append(c.getName()).append('\n');
        sb.append("class|").append(classMods(c)).append('\n');
        sb.append("super|").append(c.getGenericSuperclass() == null
                ? "none" : c.getGenericSuperclass().getTypeName()).append('\n');

        List<String> ifaces = new ArrayList<>();
        for (Type t : c.getGenericInterfaces()) {
            ifaces.add(t.getTypeName());
        }
        Collections.sort(ifaces);
        for (String i : ifaces) {
            sb.append("implements|").append(i).append('\n');
        }
        if (Serializable.class.isAssignableFrom(c)) {
            sb.append("suid|").append(ObjectStreamClass.lookup(c).getSerialVersionUID()).append('\n');
        }

        List<String> fieldLines = new ArrayList<>();
        for (Field f : c.getDeclaredFields()) {
            if (f.isSynthetic()) {
                continue;
            }
            int m = f.getModifiers();
            if (!(Modifier.isPublic(m) || Modifier.isProtected(m))) {
                continue;
            }
            fieldLines.add("F|" + fieldMods(f) + "|" + f.getGenericType().getTypeName()
                    + "|" + f.getName() + "|" + classifyFieldValue(f));
        }
        Collections.sort(fieldLines);
        for (String l : fieldLines) {
            sb.append(l).append('\n');
        }

        List<String> methodLines = new ArrayList<>();
        for (Method meth : c.getDeclaredMethods()) {
            if (meth.isSynthetic() || meth.isBridge()) {
                continue;
            }
            int m = meth.getModifiers();
            if (!(Modifier.isPublic(m) || Modifier.isProtected(m))) {
                continue;
            }
            methodLines.add("M|" + methodMods(meth) + "|" + meth.getGenericReturnType().getTypeName()
                    + "|" + meth.getName() + "|" + params(meth) + "|" + throwsStr(meth));
        }
        Collections.sort(methodLines);
        for (String l : methodLines) {
            sb.append(l).append('\n');
        }

        List<String> ctorLines = new ArrayList<>();
        for (Constructor<?> k : c.getDeclaredConstructors()) {
            if (k.isSynthetic()) {
                continue;
            }
            int m = k.getModifiers();
            if (!(Modifier.isPublic(m) || Modifier.isProtected(m))) {
                continue;
            }
            ctorLines.add("R|" + ctorMods(k) + "|" + c.getSimpleName() + "|"
                    + params(k) + "|" + throwsStr(k));
        }
        Collections.sort(ctorLines);
        for (String l : ctorLines) {
            sb.append(l).append('\n');
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------
    // Verification of members
    // ------------------------------------------------------------------

    private static void verifyFields(Class<?> c, Model expected, List<String> diffs) {
        Map<String, FieldSpec> actual = new HashMap<>();
        for (Field f : c.getDeclaredFields()) {
            if (f.isSynthetic()) {
                continue;
            }
            int m = f.getModifiers();
            if (!(Modifier.isPublic(m) || Modifier.isProtected(m))) {
                continue;
            }
            actual.put(f.getName(), new FieldSpec(fieldMods(f),
                    f.getGenericType().getTypeName(), f.getName(), classifyFieldValue(f), f));
        }
        for (FieldSpec fs : expected.fields.values()) {
            FieldSpec af = actual.get(fs.name);
            if (af == null) {
                diffs.add("missing field: " + fs.name);
                continue;
            }
            if (!fs.mods.equals(af.mods)) {
                diffs.add("field modifiers differ for " + fs.name + ": expected ["
                        + fs.mods + "], got [" + af.mods + "]");
            }
            if (!fs.type.equals(af.type)) {
                diffs.add("field type differs for " + fs.name + ": expected "
                        + fs.type + ", got " + af.type);
            }
            if (!fs.valueCode.equals(af.valueCode)) {
                diffs.add("field constant differs for " + fs.name + ": expected "
                        + fs.valueCode + ", got " + af.valueCode);
            } else if ("@object".equals(fs.valueCode)) {
                try {
                    if (af.field.get(null) == null) {
                        diffs.add("field constant is null: " + fs.name);
                    }
                } catch (IllegalAccessException e) {
                    diffs.add("cannot read field constant " + fs.name + ": " + e);
                }
            }
        }
        for (String name : actual.keySet()) {
            if (!expected.fields.containsKey(name)) {
                diffs.add("extra field: " + name);
            }
        }
    }

    private static void verifyMethods(Class<?> c, Model expected, List<String> diffs) {
        Map<String, MethodSpec> actual = new HashMap<>();
        for (Method m : c.getDeclaredMethods()) {
            if (m.isSynthetic() || m.isBridge()) {
                continue;
            }
            int mo = m.getModifiers();
            if (!(Modifier.isPublic(mo) || Modifier.isProtected(mo))) {
                continue;
            }
            String key = m.getName() + "|" + params(m);
            actual.put(key, new MethodSpec(methodMods(m),
                    m.getGenericReturnType().getTypeName(), m.getName(), params(m), throwsStr(m)));
        }
        for (MethodSpec ms : expected.methods.values()) {
            MethodSpec am = actual.get(ms.name + "|" + ms.params);
            if (am == null) {
                diffs.add("missing method: " + ms.name + "(" + ms.params + ")");
                continue;
            }
            if (!ms.mods.equals(am.mods)) {
                diffs.add("method modifiers differ for " + ms.name + "(" + ms.params
                        + "): expected [" + ms.mods + "], got [" + am.mods + "]");
            }
            if (!ms.retType.equals(am.retType)) {
                diffs.add("method return type differs for " + ms.name + "(" + ms.params
                        + "): expected " + ms.retType + ", got " + am.retType);
            }
            if (!ms.throwsStr.equals(am.throwsStr)) {
                diffs.add("method throws differ for " + ms.name + "(" + ms.params
                        + "): expected [" + ms.throwsStr + "], got [" + am.throwsStr + "]");
            }
        }
        for (String key : actual.keySet()) {
            MethodSpec am = actual.get(key);
            if (!expected.methods.containsKey(key)) {
                diffs.add("extra method: " + am.name + "(" + am.params + ")");
            }
        }
    }

    private static void verifyConstructors(Class<?> c, Model expected, List<String> diffs) {
        Map<String, CtorSpec> actual = new HashMap<>();
        for (Constructor<?> k : c.getDeclaredConstructors()) {
            if (k.isSynthetic()) {
                continue;
            }
            int mo = k.getModifiers();
            if (!(Modifier.isPublic(mo) || Modifier.isProtected(mo))) {
                continue;
            }
            actual.put(params(k), new CtorSpec(ctorMods(k), c.getSimpleName(),
                    params(k), throwsStr(k)));
        }
        for (CtorSpec cs : expected.ctors.values()) {
            CtorSpec ac = actual.get(cs.params);
            if (ac == null) {
                diffs.add("missing constructor: " + cs.simpleName + "(" + cs.params + ")");
                continue;
            }
            if (!cs.mods.equals(ac.mods)) {
                diffs.add("constructor modifiers differ for " + cs.simpleName + "("
                        + cs.params + "): expected [" + cs.mods + "], got [" + ac.mods + "]");
            }
            if (!cs.throwsStr.equals(ac.throwsStr)) {
                diffs.add("constructor throws differ for " + cs.simpleName + "("
                        + cs.params + "): expected [" + cs.throwsStr + "], got ["
                        + ac.throwsStr + "]");
            }
        }
        for (String params : actual.keySet()) {
            if (!expected.ctors.containsKey(params)) {
                CtorSpec ac = actual.get(params);
                diffs.add("extra constructor: " + ac.simpleName + "(" + ac.params + ")");
            }
        }
    }

    // ------------------------------------------------------------------
    // Modifier encodings (field vs method vs constructor access flags differ)
    // ------------------------------------------------------------------

    private static String classMods(Class<?> c) {
        StringBuilder sb = new StringBuilder();
        int m = c.getModifiers();
        if (Modifier.isPublic(m)) {
            sb.append("public ");
        } else if (Modifier.isProtected(m)) {
            sb.append("protected ");
        } else if (Modifier.isPrivate(m)) {
            sb.append("private ");
        }
        if (Modifier.isAbstract(m)) {
            sb.append("abstract ");
        }
        if (Modifier.isFinal(m)) {
            sb.append("final ");
        }
        if (c.isInterface()) {
            sb.append("interface ");
        }
        if (c.isEnum()) {
            sb.append("enum ");
        }
        if (c.isAnnotation()) {
            sb.append("annotation ");
        }
        if (c.isRecord()) {
            sb.append("record ");
        }
        return sb.toString().trim();
    }

    private static String fieldMods(Field f) {
        StringBuilder sb = new StringBuilder();
        int m = f.getModifiers();
        if (Modifier.isPublic(m)) {
            sb.append("public ");
        } else if (Modifier.isProtected(m)) {
            sb.append("protected ");
        }
        if (Modifier.isStatic(m)) {
            sb.append("static ");
        }
        if (Modifier.isFinal(m)) {
            sb.append("final ");
        }
        if (Modifier.isTransient(m)) {
            sb.append("transient ");
        }
        if (Modifier.isVolatile(m)) {
            sb.append("volatile ");
        }
        return sb.toString().trim();
    }

    private static String methodMods(Method m) {
        StringBuilder sb = new StringBuilder();
        int mm = m.getModifiers();
        if (Modifier.isPublic(mm)) {
            sb.append("public ");
        } else if (Modifier.isProtected(mm)) {
            sb.append("protected ");
        }
        if (Modifier.isStatic(mm)) {
            sb.append("static ");
        }
        if (Modifier.isFinal(mm)) {
            sb.append("final ");
        }
        if (Modifier.isAbstract(mm)) {
            sb.append("abstract ");
        }
        if (Modifier.isSynchronized(mm)) {
            sb.append("synchronized ");
        }
        if (Modifier.isNative(mm)) {
            sb.append("native ");
        }
        if (Modifier.isStrict(mm)) {
            sb.append("strictfp ");
        }
        if (m.isDefault()) {
            sb.append("default ");
        }
        if (m.isVarArgs()) {
            sb.append("varargs ");
        }
        return sb.toString().trim();
    }

    private static String ctorMods(Constructor<?> k) {
        StringBuilder sb = new StringBuilder();
        int m = k.getModifiers();
        if (Modifier.isPublic(m)) {
            sb.append("public ");
        } else if (Modifier.isProtected(m)) {
            sb.append("protected ");
        }
        if (k.isVarArgs()) {
            sb.append("varargs ");
        }
        return sb.toString().trim();
    }

    // ------------------------------------------------------------------
    // Type / value helpers
    // ------------------------------------------------------------------

    private static String params(Executable e) {
        Type[] ts = e.getGenericParameterTypes();
        List<String> names = new ArrayList<>(ts.length);
        for (Type t : ts) {
            names.add(t.getTypeName());
        }
        return String.join(",", names);
    }

    private static String throwsStr(Executable e) {
        List<String> names = new ArrayList<>();
        for (Class<?> t : e.getExceptionTypes()) {
            names.add(t.getName());
        }
        Collections.sort(names);
        return String.join(",", names);
    }

    /**
     * Classify the constant value of a public/protected field.
     *  - {@code "@instance"} for instance fields (no value compared)
     *  - {@code "@constant"} for platform-dependent constants (value not pinned)
     *  - {@code "@object"} for object-typed constants (checked for non-null only)
     *  - a canonical literal for portable primitive / String constants
     */
    private static String classifyFieldValue(Field f) {
        if (!Modifier.isStatic(f.getModifiers())) {
            // Instance fields have no ConstantValue attribute; compare
            // modifiers / type / name only.
            return "@instance";
        }
        if (PLATFORM_VARIABLE_CONSTANTS.contains(
                f.getDeclaringClass().getName() + "." + f.getName())) {
            return "@constant";
        }
        Class<?> t = f.getType();
        if (!t.isPrimitive() && t != String.class) {
            return "@object";
        }
        try {
            Object v = f.get(null);
            if (t == boolean.class) {
                return String.valueOf(v);
            }
            if (t == char.class) {
                return "char:" + (int) (Character) v;
            }
            if (t == byte.class) {
                return String.valueOf((Byte) v);
            }
            if (t == short.class) {
                return String.valueOf((Short) v);
            }
            if (t == int.class) {
                return String.valueOf((Integer) v);
            }
            if (t == long.class) {
                return String.valueOf((Long) v);
            }
            if (t == float.class) {
                return Float.toHexString((Float) v);
            }
            if (t == double.class) {
                return Double.toHexString((Double) v);
            }
            return quote((String) v);
        } catch (IllegalAccessException e) {
            return "@unreadable:" + e.getClass().getSimpleName();
        }
    }

    private static String quote(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            switch (ch) {
                case '\\' -> sb.append("\\\\");
                case '"' -> sb.append("\\\"");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> sb.append(ch);
            }
        }
        return sb.append('"').toString();
    }

    // ------------------------------------------------------------------
    // Golden model + parser
    // ------------------------------------------------------------------

    private static final class Model {
        String classMods = "";
        String superType = "none";
        final SortedSet<String> ifaces = new TreeSet<>();
        Long suid;
        final Map<String, FieldSpec> fields = new HashMap<>();
        final Map<String, MethodSpec> methods = new HashMap<>();
        final Map<String, CtorSpec> ctors = new HashMap<>();
    }

    private static final class FieldSpec {
        final String mods;
        final String type;
        final String name;
        final String valueCode;
        final Field field; // non-null only for the actual (reflection) side

        FieldSpec(String mods, String type, String name, String valueCode) {
            this(mods, type, name, valueCode, null);
        }

        FieldSpec(String mods, String type, String name, String valueCode, Field field) {
            this.mods = mods;
            this.type = type;
            this.name = name;
            this.valueCode = valueCode;
            this.field = field;
        }
    }

    private static final class MethodSpec {
        final String mods;
        final String retType;
        final String name;
        final String params;
        final String throwsStr;

        MethodSpec(String mods, String retType, String name, String params, String throwsStr) {
            this.mods = mods;
            this.retType = retType;
            this.name = name;
            this.params = params;
            this.throwsStr = throwsStr;
        }
    }

    private static final class CtorSpec {
        final String mods;
        final String simpleName;
        final String params;
        final String throwsStr;

        CtorSpec(String mods, String simpleName, String params, String throwsStr) {
            this.mods = mods;
            this.simpleName = simpleName;
            this.params = params;
            this.throwsStr = throwsStr;
        }
    }

    private static Model parse(String golden) {
        Model model = new Model();
        String[] lines = golden.split("\n", -1);
        for (String raw : lines) {
            String line = raw.endsWith("\r") ? raw.substring(0, raw.length() - 1) : raw;
            if (line.isEmpty() || line.startsWith("## ")) {
                continue;
            }
            String[] f = line.split("\\|", -1);
            switch (f[0]) {
                case "class" -> model.classMods = f[1];
                case "super" -> model.superType = f[1];
                case "implements" -> model.ifaces.add(f[1]);
                case "suid" -> model.suid = Long.parseLong(f[1]);
                case "F" -> model.fields.put(f[3], new FieldSpec(f[1], f[2], f[3], f[4]));
                case "M" -> model.methods.put(f[3] + "|" + f[4],
                        new MethodSpec(f[1], f[2], f[3], f[4], f[5]));
                case "R" -> model.ctors.put(f[3], new CtorSpec(f[1], f[2], f[3], f[4]));
                default -> throw new IllegalArgumentException(
                        "unrecognized golden line: " + line);
            }
        }
        return model;
    }
}
