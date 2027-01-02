/*
 * @test
 * @summary JVMS 3 (Java SE 8): the compiler translates Java constructs into
 *          JVM constructs: a default constructor is generated when none is
 *          declared, an inner class gets a synthetic field for its enclosing
 *          instance and synthetic accessors for private members, and string
 *          concatenation of run-time operands is compiled into StringBuilder
 *          construction plus append/toString calls.
 * @run main CompilerGeneratedTest
 */
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

public class CompilerGeneratedTest {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class NoCtor {}

    static class InnerHost {
        private int x = 5;
        class Inner { int get() { return x; } }
    }

    // Operands come from parameters so the concatenation is not a compile-time
    // constant expression and must be emitted as StringBuilder calls.
    static String concat(int n, double d) {
        return "a" + n + "b" + d;
    }

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    // Minimal class-file reader: cp strings/class names/member refs and the
    // Code bytes of each method keyed by name.
    static Object[] parse(byte[] b) throws Exception {
        DataInputStream d = new DataInputStream(new java.io.ByteArrayInputStream(b));
        d.readInt(); d.readUnsignedShort(); d.readUnsignedShort();
        int n = d.readUnsignedShort();
        int[] tag = new int[n];
        String[] utf = new String[n];
        int[] classIdx = new int[n];
        int[] ntName = new int[n], ntDesc = new int[n];
        int[] refClass = new int[n], refNT = new int[n];
        for (int i = 1; i < n; i++) {
            int t = d.readUnsignedByte();
            tag[i] = t;
            if (t == 1) {
                int len = d.readUnsignedShort(); byte[] s = new byte[len]; d.readFully(s);
                utf[i] = new String(s, "UTF-8");
            } else if (t == 7) classIdx[i] = d.readUnsignedShort();
            else if (t == 3 || t == 4) d.readInt();
            else if (t == 5 || t == 6) { d.readLong(); i++; }
            else if (t == 8 || t == 16 || t == 19 || t == 20) d.readUnsignedShort();
            else if (t == 12) { ntName[i] = d.readUnsignedShort(); ntDesc[i] = d.readUnsignedShort(); }
            else if (t == 9 || t == 10 || t == 11) { refClass[i] = d.readUnsignedShort(); refNT[i] = d.readUnsignedShort(); }
            else if (t == 17 || t == 18) { d.readUnsignedShort(); d.readUnsignedShort(); }
            else if (t == 15) { d.readUnsignedByte(); d.readUnsignedShort(); }
        }
        String[] className = new String[n];
        String[] memberClass = new String[n], memberName = new String[n], memberDesc = new String[n];
        for (int i = 1; i < n; i++) {
            if (tag[i] == 7) className[i] = utf[classIdx[i]];
            if (tag[i] == 9 || tag[i] == 10 || tag[i] == 11) {
                memberClass[i] = utf[classIdx[refClass[i]]];
                memberName[i] = utf[ntName[refNT[i]]];
                memberDesc[i] = utf[ntDesc[refNT[i]]];
            }
        }
        d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
        int ic = d.readUnsignedShort();
        for (int i = 0; i < ic; i++) d.readUnsignedShort();
        int fc = d.readUnsignedShort();
        for (int i = 0; i < fc; i++) {
            d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            for (int j = 0; j < ac; j++) { d.readUnsignedShort(); int len = d.readInt(); d.skipBytes(len); }
        }
        int mc = d.readUnsignedShort();
        java.util.Map<String, byte[]> code = new java.util.HashMap<String, byte[]>();
        for (int i = 0; i < mc; i++) {
            d.readUnsignedShort();
            int nameIdx = d.readUnsignedShort();
            d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            byte[] firstCode = null;
            for (int j = 0; j < ac; j++) {
                d.readUnsignedShort(); int len = d.readInt();
                byte[] attr = new byte[len]; d.readFully(attr);
                if (firstCode == null && len >= 8) {
                    int clen = ((attr[4] & 0xff) << 24) | ((attr[5] & 0xff) << 16)
                             | ((attr[6] & 0xff) << 8) | (attr[7] & 0xff);
                    if (clen > 0 && 8 + clen <= len) {
                        firstCode = new byte[clen];
                        System.arraycopy(attr, 8, firstCode, 0, clen);
                    }
                }
            }
            code.put(utf[nameIdx], firstCode);
        }
        return new Object[]{tag, utf, className, memberClass, memberName, memberDesc, code};
    }

    static boolean hasString(byte[] b, String s) throws Exception {
        Object[] p = parse(b);
        int[] tag = (int[]) p[0];
        String[] utf = (String[]) p[1];
        for (int i = 1; i < tag.length; i++) if (tag[i] == 1 && s.equals(utf[i])) return true;
        return false;
    }

    public static void main(String[] args) throws Exception {
        // A default constructor is generated when no constructor is declared.
        Constructor<?> c;
        try {
            c = NoCtor.class.getDeclaredConstructor();
        } catch (NoSuchMethodException e) {
            throw new AssertionError("default constructor was not generated", e);
        }
        check(c.getParameterTypes().length == 0 && c.getDeclaringClass() == NoCtor.class,
                "generated default constructor takes no arguments and belongs to NoCtor");
        check(c.newInstance() instanceof NoCtor, "generated default constructor creates an instance");

        // An inner class carries a synthetic field referencing its enclosing instance.
        Field[] fields = InnerHost.Inner.class.getDeclaredFields();
        boolean synthetic = false;
        for (Field f : fields) {
            if (f.isSynthetic() && Modifier.isFinal(f.getModifiers())) synthetic = true;
        }
        check(synthetic, "synthetic final enclosing-instance field expected");

        // The inner class can reach the host's private field via a synthetic accessor.
        InnerHost host = new InnerHost();
        check(host.new Inner().get() == 5, "inner access to private field");

        // String concatenation with run-time operands compiles to StringBuilder.
        check("a1b2.5".equals(concat(1, 2.5)), "concatenation result");
        byte[] b = readAll(CompilerGeneratedTest.class
                .getResourceAsStream("CompilerGeneratedTest.class"));
        Object[] p = parse(b);
        String[] memberClass = (String[]) p[3], memberName = (String[]) p[4], memberDesc = (String[]) p[5];
        @SuppressWarnings("unchecked")
        java.util.Map<String, byte[]> code = (java.util.Map<String, byte[]>) p[6];
        byte[] mc = code.get("concat");
        check(mc != null && (mc[0] & 0xff) == 0xBB,
                "concat starts with new (0xBB)");
        int newIdx = ((mc[1] & 0xff) << 8) | (mc[2] & 0xff);
        String[] className = (String[]) p[2];
        check("java/lang/StringBuilder".equals(className[newIdx]),
                "concat allocates a StringBuilder");
        int appends = 0;
        boolean initSeen = false, toStringSeen = false;
        for (int i = 0; i + 2 < mc.length; i++) {
            int op = mc[i] & 0xff;
            if (op == 0xB6 || op == 0xB7 || op == 0xB8) {
                int idx = ((mc[i + 1] & 0xff) << 8) | (mc[i + 2] & 0xff);
                if (idx < memberClass.length
                        && "java/lang/StringBuilder".equals(memberClass[idx])) {
                    if (op == 0xB7 && "<init>".equals(memberName[idx])
                            && "()V".equals(memberDesc[idx])) initSeen = true;
                    if (op == 0xB6 && "append".equals(memberName[idx])) appends++;
                    if (op == 0xB6 && "toString".equals(memberName[idx])) toStringSeen = true;
                }
            }
        }
        check(initSeen, "concat calls StringBuilder.<init>()V via invokespecial");
        check(appends >= 4, "concat calls StringBuilder.append for each operand, got " + appends);
        check(toStringSeen, "concat calls StringBuilder.toString");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
