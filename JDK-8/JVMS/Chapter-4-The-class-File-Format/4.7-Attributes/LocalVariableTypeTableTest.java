/*
 * @test
 * @summary JVMS 4.7.14: LocalVariableTypeTable carries Signature information
 *          for local variables whose type uses type variables or
 *          parameterized types; such variables also appear in
 *          LocalVariableTable.  javac -g output for a generic method with a
 *          parameterized local and a type-variable parameter is parsed and
 *          the signature_index strings and matching entries are checked.
 * @compile -g LocalVarTypeHelper.java
 * @run main LocalVariableTypeTableTest
 */

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class LocalVariableTypeTableTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static byte[] resource(String name) throws Exception {
        try (InputStream in = LocalVariableTypeTableTest.class.getResourceAsStream(name)) {
            if (in == null) throw new AssertionError("resource not found: " + name);
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] buf = new byte[4096]; int n;
            while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
            return o.toByteArray();
        }
    }

    static final class LocalEntry {
        int start, length, index;
        String name, type;
    }

    static byte[] codeOf(byte[] bytes, String targetMethod) throws Exception {
        DataInputStream d = new DataInputStream(new ByteArrayInputStream(bytes));
        d.readInt(); d.readUnsignedShort(); d.readUnsignedShort();
        int cpCount = d.readUnsignedShort();
        String[] utf = new String[cpCount];
        for (int i = 1; i < cpCount; i++) {
            int tag = d.readUnsignedByte();
            if (tag == 1) utf[i] = d.readUTF();
            else if (tag == 3 || tag == 4) d.readInt();
            else if (tag == 5 || tag == 6) { d.readLong(); i++; }
            else if (tag == 7 || tag == 8 || tag == 16 || tag == 19 || tag == 20) d.readUnsignedShort();
            else if (tag == 9 || tag == 10 || tag == 11 || tag == 12 || tag == 17 || tag == 18) {
                d.readUnsignedShort(); d.readUnsignedShort();
            } else if (tag == 15) { d.readUnsignedByte(); d.readUnsignedShort(); }
            else throw new AssertionError("unknown cp tag " + tag);
        }
        d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
        int ifaces = d.readUnsignedShort();
        for (int i = 0; i < ifaces; i++) d.readUnsignedShort();
        int fields = d.readUnsignedShort();
        for (int i = 0; i < fields; i++) {
            d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            for (int j = 0; j < ac; j++) { d.readUnsignedShort(); d.skipBytes(d.readInt()); }
        }
        int methods = d.readUnsignedShort();
        for (int i = 0; i < methods; i++) {
            d.readUnsignedShort();
            String name = utf[d.readUnsignedShort()];
            d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            for (int j = 0; j < ac; j++) {
                String an = utf[d.readUnsignedShort()];
                int len = d.readInt();
                if (name.equals(targetMethod) && "Code".equals(an)) {
                    byte[] payload = new byte[len];
                    d.readFully(payload);
                    return payload;
                }
                d.skipBytes(len);
            }
        }
        throw new AssertionError("method " + targetMethod + " Code attribute not found");
    }

    public static void main(String[] args) throws Exception {
        byte[] classBytes = resource("LocalVarTypeHelper.class");
        byte[] codeAttr = codeOf(classBytes, "generic");

        // Re-parse the Code attribute: max_stack, max_locals, code, exception
        // table, then sub-attributes.
        DataInputStream d = new DataInputStream(new ByteArrayInputStream(codeAttr));
        int maxStack = d.readUnsignedShort();
        int maxLocals = d.readUnsignedShort();
        int codeLen = d.readInt();
        d.skipBytes(codeLen);
        int exLen = d.readUnsignedShort();
        d.skipBytes(exLen * 8);
        int subCount = d.readUnsignedShort();
        // The constant pool of the class is needed to resolve names; re-read
        // it from classBytes via a tiny helper parser.
        DataInputStream cd = new DataInputStream(new ByteArrayInputStream(classBytes));
        cd.readInt(); cd.readUnsignedShort(); cd.readUnsignedShort();
        int cpCount = cd.readUnsignedShort();
        String[] utf = new String[cpCount];
        for (int i = 1; i < cpCount; i++) {
            int tag = cd.readUnsignedByte();
            if (tag == 1) utf[i] = cd.readUTF();
            else if (tag == 3 || tag == 4) cd.readInt();
            else if (tag == 5 || tag == 6) { cd.readLong(); i++; }
            else if (tag == 7 || tag == 8 || tag == 16 || tag == 19 || tag == 20) cd.readUnsignedShort();
            else if (tag == 9 || tag == 10 || tag == 11 || tag == 12 || tag == 17 || tag == 18) {
                cd.readUnsignedShort(); cd.readUnsignedShort();
            } else if (tag == 15) { cd.readUnsignedByte(); cd.readUnsignedShort(); }
        }

        List<LocalEntry> lvt = new ArrayList<LocalEntry>();
        List<LocalEntry> lvtt = new ArrayList<LocalEntry>();
        boolean hasLvt = false, hasLvtt = false;
        for (int i = 0; i < subCount; i++) {
            int ni = d.readUnsignedShort();
            int len = d.readInt();
            String an = utf[ni];
            byte[] payload = new byte[len];
            d.readFully(payload);
            if ("LocalVariableTable".equals(an) || "LocalVariableTypeTable".equals(an)) {
                DataInputStream pd = new DataInputStream(new ByteArrayInputStream(payload));
                int n = pd.readUnsignedShort();
                for (int j = 0; j < n; j++) {
                    LocalEntry e = new LocalEntry();
                    e.start = pd.readUnsignedShort();
                    e.length = pd.readUnsignedShort();
                    e.name = utf[pd.readUnsignedShort()];
                    e.type = utf[pd.readUnsignedShort()];
                    e.index = pd.readUnsignedShort();
                    if ("LocalVariableTable".equals(an)) {
                        hasLvt = true; lvt.add(e);
                    } else {
                        hasLvtt = true; lvtt.add(e);
                    }
                }
            }
        }
        check(d.available() == 0, "Code sub-attributes consume the Code attribute");

        check(hasLvt, "generic method has LocalVariableTable");
        check(hasLvtt, "generic method has LocalVariableTypeTable");
        check(maxStack >= 1 && maxLocals >= 2, "Code max_stack/max_locals sane");

        LocalEntry tLvtt = null, xLvtt = null;
        for (LocalEntry e : lvtt) {
            if ("t".equals(e.name)) tLvtt = e;
            if ("x".equals(e.name)) xLvtt = e;
        }
        check(tLvtt != null && "TT;".equals(tLvtt.type),
                "LocalVariableTypeTable signature for t is TT;, got "
                + (tLvtt == null ? null : tLvtt.type));
        check(xLvtt != null && "Ljava/util/List<Ljava/lang/String;>;".equals(xLvtt.type),
                "LocalVariableTypeTable signature for x, got "
                + (xLvtt == null ? null : xLvtt.type));

        // Both variables also appear in LocalVariableTable with matching
        // ranges and descriptors.
        LocalEntry tLvt = null, xLvt = null;
        for (LocalEntry e : lvt) {
            if ("t".equals(e.name)) tLvt = e;
            if ("x".equals(e.name)) xLvt = e;
        }
        check(tLvt != null && "Ljava/lang/Object;".equals(tLvt.type)
                && tLvt.start == tLvtt.start && tLvt.length == tLvtt.length
                && tLvt.index == tLvtt.index,
                "t appears in LocalVariableTable with matching range/index");
        check(xLvt != null && "Ljava/util/List;".equals(xLvt.type)
                && xLvt.start == xLvtt.start && xLvt.length == xLvtt.length
                && xLvt.index == xLvtt.index,
                "x appears in LocalVariableTable with matching range/index");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
