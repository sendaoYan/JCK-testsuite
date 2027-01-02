// Minimal class file builder used by tests that need hand-crafted constant
// pool entries (ldc of a Long/Double, malformed StackMapTable, version 49/50
// class files, etc.).  Not a test by itself.

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ClassFileBuilder {
    public static final int ACC_PUBLIC = 0x0001;
    public static final int ACC_PRIVATE = 0x0002;
    public static final int ACC_PROTECTED = 0x0004;
    public static final int ACC_STATIC = 0x0008;
    public static final int ACC_FINAL = 0x0010;
    public static final int ACC_SUPER = 0x0020;
    public static final int ACC_INTERFACE = 0x0200;
    public static final int ACC_ABSTRACT = 0x0400;
    public static final int ACC_VARARGS = 0x0080;

    public static class Method {
        int access;
        String name;
        String desc;
        int maxStack;
        int maxLocals;
        byte[] code;
        int[][] handlers;
        byte[] stackMapTable;
        Method(int access, String name, String desc) {
            this.access = access; this.name = name; this.desc = desc;
        }
        public Method code(int maxStack, int maxLocals, int... opcodes) {
            this.maxStack = maxStack; this.maxLocals = maxLocals;
            this.code = new byte[opcodes.length];
            for (int i = 0; i < opcodes.length; i++) this.code[i] = (byte) opcodes[i];
            return this;
        }
        public Method codeBytes(int maxStack, int maxLocals, byte[] code) {
            this.maxStack = maxStack; this.maxLocals = maxLocals; this.code = code;
            return this;
        }
        public Method handlers(int[]... hs) { this.handlers = hs; return this; }
        public Method stackMap(byte[] raw) { this.stackMapTable = raw; return this; }
    }

    public static class Field {
        int access; String name; String desc; int constantValue = -1;
        Field(int access, String name, String desc) {
            this.access = access; this.name = name; this.desc = desc;
        }
        public Field constantValue(int cpIndex) { this.constantValue = cpIndex; return this; }
    }

    public static class Bootstrap {
        int methodRef; int[] args;
        public Bootstrap(int methodRef, int... args) { this.methodRef = methodRef; this.args = args; }
    }

    ByteArrayOutputStream cpBytes = new ByteArrayOutputStream();
    DataOutputStream cpOut = new DataOutputStream(cpBytes);
    int cpCount = 1;
    int major = 52, minor = 0;
    int access = ACC_PUBLIC | ACC_SUPER;
    String thisName;
    String superName = "java/lang/Object";
    List<Integer> interfaces = new ArrayList<Integer>();
    List<Field> fields = new ArrayList<Field>();
    List<Method> methods = new ArrayList<Method>();
    List<Bootstrap> bootstraps = new ArrayList<Bootstrap>();
    int sourceFileIndex = -1;

    public ClassFileBuilder(String thisName) { this(thisName, 52); }
    public ClassFileBuilder(String thisName, int major) {
        this.thisName = thisName;
        this.major = major;
    }
    public ClassFileBuilder access(int a) { this.access = a; return this; }
    public ClassFileBuilder superName(String s) { this.superName = s; return this; }
    public ClassFileBuilder version(int major, int minor) { this.major = major; this.minor = minor; return this; }
    public ClassFileBuilder sourceFile(String s) { this.sourceFileIndex = utf8(s); return this; }

    public int utf8(String s) {
        try {
            cpOut.writeByte(1);
            byte[] b = s.getBytes("UTF-8");
            cpOut.writeShort(b.length);
            cpOut.write(b);
            return cpCount++;
        } catch (IOException e) { throw new RuntimeException(e); }
    }
    public int cls(String name) {
        int u = utf8(name);
        return raw(7, u, 0);
    }
    private int raw(int tag, int a, int b) {
        try {
            cpOut.writeByte(tag);
            if (tag == 7 || tag == 8 || tag == 16 || tag == 19 || tag == 20) {
                cpOut.writeShort(a);
            } else if (tag == 9 || tag == 10 || tag == 11 || tag == 12 || tag == 17 || tag == 18) {
                cpOut.writeShort(a); cpOut.writeShort(b);
            } else if (tag == 15) {
                cpOut.writeByte(a); cpOut.writeShort(b);
            }
            return cpCount++;
        } catch (IOException e) { throw new RuntimeException(e); }
    }
    public int string(String s) { return raw(8, utf8(s), 0); }
    public int integer(int v) {
        try { cpOut.writeByte(3); cpOut.writeInt(v); return cpCount++; }
        catch (IOException e) { throw new RuntimeException(e); }
    }
    public int flt(float v) {
        try { cpOut.writeByte(4); cpOut.writeFloat(v); return cpCount++; }
        catch (IOException e) { throw new RuntimeException(e); }
    }
    public int lng(long v) {
        try { cpOut.writeByte(5); cpOut.writeLong(v); int idx = cpCount; cpCount += 2; return idx; }
        catch (IOException e) { throw new RuntimeException(e); }
    }
    public int dbl(double v) {
        try { cpOut.writeByte(6); cpOut.writeDouble(v); int idx = cpCount; cpCount += 2; return idx; }
        catch (IOException e) { throw new RuntimeException(e); }
    }
    public int nameAndType(String name, String desc) {
        return raw(12, utf8(name), utf8(desc));
    }
    public int fieldref(String cls, String name, String desc) {
        return raw(9, cls(cls), nameAndType(name, desc));
    }
    public int methodref(String cls, String name, String desc) {
        return raw(10, cls(cls), nameAndType(name, desc));
    }
    public int imethodref(String cls, String name, String desc) {
        return raw(11, cls(cls), nameAndType(name, desc));
    }
    public int methodType(String desc) { return raw(16, utf8(desc), 0); }
    public int methodHandle(int kind, int refIndex) { return raw(15, kind, refIndex); }
    public int invokeDynamic(String name, String desc, int bootstrapIndex) {
        return raw(18, bootstrapIndex, nameAndType(name, desc));
    }

    public ClassFileBuilder addInterface(String iface) {
        interfaces.add(cls(iface));
        return this;
    }
    public Field addField(int access, String name, String desc) {
        Field f = new Field(access, name, desc);
        fields.add(f);
        return f;
    }
    public Method addMethod(int access, String name, String desc) {
        Method m = new Method(access, name, desc);
        methods.add(m);
        return m;
    }
    public ClassFileBuilder addBootstrap(int methodHandleIndex, int... args) {
        bootstraps.add(new Bootstrap(methodHandleIndex, args));
        return this;
    }
    public ClassFileBuilder addDefaultInit() {
        int superRef = methodref(superName, "<init>", "()V");
        addMethod(ACC_PUBLIC, "<init>", "()V").code(1, 1,
                0x2A, 0xB7, (superRef >> 8) & 0xFF, superRef & 0xFF, 0xB1);
        return this;
    }

    public byte[] build() {
        try {
            // Pre-pass: materialize every constant pool entry needed below.
            int codeUtf8 = utf8("Code");
            int constantValueUtf8 = -1;
            for (Field f : fields) if (f.constantValue >= 0) { constantValueUtf8 = utf8("ConstantValue"); break; }
            int stackMapUtf8 = -1;
            for (Method m : methods) if (m.stackMapTable != null) { stackMapUtf8 = utf8("StackMapTable"); break; }
            int bootstrapUtf8 = bootstraps.isEmpty() ? -1 : utf8("BootstrapMethods");
            int sourceUtf8 = sourceFileIndex >= 0 ? utf8("SourceFile") : -1;
            int thisIdx = cls(thisName);
            int superIdx = superName == null ? 0 : cls(superName);
            int[] fieldNames = new int[fields.size()];
            int[] fieldDescs = new int[fields.size()];
            for (int i = 0; i < fields.size(); i++) {
                fieldNames[i] = utf8(fields.get(i).name);
                fieldDescs[i] = utf8(fields.get(i).desc);
            }
            int[] methNames = new int[methods.size()];
            int[] methDescs = new int[methods.size()];
            for (int i = 0; i < methods.size(); i++) {
                methNames[i] = utf8(methods.get(i).name);
                methDescs[i] = utf8(methods.get(i).desc);
            }

            ByteArrayOutputStream o = new ByteArrayOutputStream();
            DataOutputStream d = new DataOutputStream(o);
            d.writeInt(0xCAFEBABE);
            d.writeShort(minor);
            d.writeShort(major);
            d.writeShort(cpCount);
            d.write(cpBytes.toByteArray());
            d.writeShort(access);
            d.writeShort(thisIdx);
            d.writeShort(superIdx);
            d.writeShort(interfaces.size());
            for (int i : interfaces) d.writeShort(i);

            d.writeShort(fields.size());
            for (int i = 0; i < fields.size(); i++) {
                Field f = fields.get(i);
                d.writeShort(f.access);
                d.writeShort(fieldNames[i]);
                d.writeShort(fieldDescs[i]);
                if (f.constantValue >= 0) {
                    d.writeShort(1);
                    d.writeShort(constantValueUtf8);
                    d.writeInt(2);
                    d.writeShort(f.constantValue);
                } else {
                    d.writeShort(0);
                }
            }

            d.writeShort(methods.size());
            for (int i = 0; i < methods.size(); i++) {
                Method m = methods.get(i);
                d.writeShort(m.access);
                d.writeShort(methNames[i]);
                d.writeShort(methDescs[i]);
                if (m.code == null) {
                    d.writeShort(0);
                    continue;
                }
                ByteArrayOutputStream ca = new ByteArrayOutputStream();
                DataOutputStream cad = new DataOutputStream(ca);
                cad.writeShort(m.maxStack);
                cad.writeShort(m.maxLocals);
                cad.writeInt(m.code.length);
                cad.write(m.code);
                int hc = m.handlers == null ? 0 : m.handlers.length;
                cad.writeShort(hc);
                for (int j = 0; j < hc; j++) {
                    int[] h = m.handlers[j];
                    cad.writeShort(h[0]); cad.writeShort(h[1]);
                    cad.writeShort(h[2]); cad.writeShort(h[3]);
                }
                int subAttrs = (m.stackMapTable != null ? 1 : 0);
                cad.writeShort(subAttrs);
                if (m.stackMapTable != null) {
                    cad.writeShort(stackMapUtf8);
                    cad.writeInt(m.stackMapTable.length);
                    cad.write(m.stackMapTable);
                }
                byte[] codeAttr = ca.toByteArray();
                d.writeShort(1);
                d.writeShort(codeUtf8);
                d.writeInt(codeAttr.length);
                d.write(codeAttr);
            }

            int classAttrs = (sourceFileIndex >= 0 ? 1 : 0) + (bootstraps.isEmpty() ? 0 : 1);
            d.writeShort(classAttrs);
            if (sourceFileIndex >= 0) {
                d.writeShort(sourceUtf8);
                d.writeInt(2);
                d.writeShort(sourceFileIndex);
            }
            if (!bootstraps.isEmpty()) {
                ByteArrayOutputStream ba = new ByteArrayOutputStream();
                DataOutputStream bad = new DataOutputStream(ba);
                bad.writeShort(bootstraps.size());
                for (Bootstrap b : bootstraps) {
                    bad.writeShort(b.methodRef);
                    bad.writeShort(b.args.length);
                    for (int a : b.args) bad.writeShort(a);
                }
                byte[] bb = ba.toByteArray();
                d.writeShort(bootstrapUtf8);
                d.writeInt(bb.length);
                d.write(bb);
            }
            return o.toByteArray();
        } catch (IOException e) { throw new RuntimeException(e); }
    }
}
