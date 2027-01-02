/*
 * @test
 * @summary JLS 8.4.8.3/15.12.4.5 (with JVMS 4.7.9 Signature): generic types
 *          are erased into their bounds in the bytecode descriptors (a T
 *          field becomes Object) while the Signature attribute retains the
 *          type variable, and a class implementing Comparable<Item> gains a
 *          synthetic bridge method compareTo(Object) whose body casts the
 *          argument and invokes compareTo(Item) with invokevirtual.
 * @run main TypeErasureBridgeMethods
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class TypeErasureBridgeMethods {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Holder<T> {
        T value;
        public T get() { return value; }
    }

    static class Item implements Comparable<Item> {
        int id;
        Item(int id) { this.id = id; }
        public int compareTo(Item o) { return Integer.compare(id, o.id); }
    }

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    // Returns { className[], memberClass[], memberName[], memberDesc[],
    //           Map<"name+descriptor", codeBytes> }.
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
            int descIdx = d.readUnsignedShort();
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
            code.put(utf[nameIdx] + utf[descIdx], firstCode);
        }
        return new Object[]{className, memberClass, memberName, memberDesc, code};
    }

    public static void main(String[] args) throws Exception {
        // Erasure: the field descriptor is Object, not T.
        Field f = Holder.class.getDeclaredField("value");
        check(f.getType() == Object.class, "generic field erases to Object");

        // Signature attribute: the type variable is preserved generically.
        Method get = Holder.class.getMethod("get");
        check("T".equals(get.getGenericReturnType().getTypeName()),
                "Signature attribute preserves the type variable");

        // Bridge method generated by the compiler for Comparable<Item>.
        int bridge = 0;
        int exact = 0;
        for (Method m : Item.class.getDeclaredMethods()) {
            if (m.getName().equals("compareTo")) {
                if (m.isSynthetic() && m.isBridge()
                        && m.getParameterTypes()[0] == Object.class) {
                    bridge++;
                } else if (!m.isBridge()
                        && m.getParameterTypes()[0] == Item.class) {
                    exact++;
                }
            }
        }
        check(bridge == 1, "synthetic bridge compareTo(Object) generated");
        check(exact == 1, "exact compareTo(Item) present");

        // Bridge body: casts the Object argument to Item and invokes
        // compareTo(Item) with invokevirtual.
        byte[] b = readAll(TypeErasureBridgeMethods.class
                .getResourceAsStream("TypeErasureBridgeMethods$Item.class"));
        Object[] p = parse(b);
        String[] className = (String[]) p[0], memberClass = (String[]) p[1];
        String[] memberName = (String[]) p[2], memberDesc = (String[]) p[3];
        @SuppressWarnings("unchecked")
        java.util.Map<String, byte[]> code = (java.util.Map<String, byte[]>) p[4];
        byte[] bridgeCode = code.get("compareTo(Ljava/lang/Object;)I");
        check(bridgeCode != null, "bridge method compareTo(Object) found in class file");
        boolean checkcast = false, invoke = false;
        for (int i = 0; i + 2 < bridgeCode.length; i++) {
            int op = bridgeCode[i] & 0xff;
            int idx = ((bridgeCode[i + 1] & 0xff) << 8) | (bridgeCode[i + 2] & 0xff);
            if (idx >= memberName.length) continue;
            if (op == 0xC0 && "TypeErasureBridgeMethods$Item".equals(className[idx])) {
                checkcast = true;
            }
            if (op == 0xB6 && "compareTo".equals(memberName[idx])
                    && "(LTypeErasureBridgeMethods$Item;)I".equals(memberDesc[idx])) {
                invoke = true;
            }
        }
        check(checkcast, "bridge casts the argument to Item (checkcast)");
        check(invoke, "bridge calls compareTo(Item) with invokevirtual");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
