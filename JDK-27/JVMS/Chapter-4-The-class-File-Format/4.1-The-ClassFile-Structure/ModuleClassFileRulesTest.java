/*
 * @test
 * @summary JVMS 4.1: when ACC_MODULE is set, major version must be >= 53.0,
 *          no other access flag may be set, this_class must be module-info,
 *          super_class/interfaces/fields/methods must be zero, exactly one
 *          Module attribute must be present, and only Module, ModulePackages,
 *          ModuleMainClass, InnerClasses, SourceFile, SourceDebugExtension,
 *          RuntimeVisibleAnnotations and RuntimeInvisibleAnnotations are
 *          allowed among predefined attributes (checked via ModuleDescriptor).
 * @run main ModuleClassFileRulesTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.lang.module.InvalidModuleDescriptorException;
import java.lang.module.ModuleDescriptor;
import java.nio.ByteBuffer;

public class ModuleClassFileRulesTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // attrMode: 0 = Module only; 1 = two Module attrs; 2 = no attr;
    //           3 = Module + SourceFile; 4 = Module + ConstantValue.
    static byte[] moduleInfo(int major, int access, boolean withSuper,
                             boolean withInterface, boolean withField,
                             boolean withMethod, int attrMode) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, major);
        u2(d, 21);
        utf8(d, "module-info");          // #1
        u1(d, 7); u2(d, 1);              // #2 Class module-info
        utf8(d, "Module");               // #3
        utf8(d, "m");                    // #4
        u1(d, 19); u2(d, 4);             // #5 Module m
        utf8(d, "java.base");            // #6
        u1(d, 19); u2(d, 6);             // #7 Module java.base
        utf8(d, "p");                    // #8
        u1(d, 20); u2(d, 8);             // #9 Package p
        utf8(d, "SourceFile");           // #10
        utf8(d, "module-info.java");     // #11
        utf8(d, "java/lang/Object");     // #12
        u1(d, 7); u2(d, 12);             // #13 Class Object
        utf8(d, "java/lang/Runnable");   // #14
        u1(d, 7); u2(d, 14);             // #15 Class Runnable
        utf8(d, "f");                    // #16
        utf8(d, "I");                    // #17
        utf8(d, "name");                 // #18
        utf8(d, "()V");                  // #19
        utf8(d, "ConstantValue");        // #20

        // Module attribute payload (JVMS 4.7.25).
        ByteArrayOutputStream m = new ByteArrayOutputStream();
        DataOutputStream md = new DataOutputStream(m);
        u2(md, 5);                        // module_name_index
        u2(md, 0);                        // module_flags
        u2(md, 0);                        // module_version_index
        u2(md, 1);                        // requires_count
        u2(md, 7); u2(md, 0x8000); u2(md, 0); // requires java.base
        u2(md, 1);                        // exports_count
        u2(md, 9); u2(md, 0); u2(md, 0);  // exports p unqualified
        u2(md, 0);                        // opens_count
        u2(md, 0);                        // uses_count
        u2(md, 0);                        // provides_count
        byte[] modulePayload = m.toByteArray();

        u2(d, access);
        u2(d, 2);                         // this_class = module-info
        u2(d, withSuper ? 13 : 0);
        u2(d, withInterface ? 1 : 0);
        if (withInterface) u2(d, 15);
        u2(d, withField ? 1 : 0);
        if (withField) {
            u2(d, 0x0009); u2(d, 16); u2(d, 17); u2(d, 0);
        }
        u2(d, withMethod ? 1 : 0);
        if (withMethod) {
            u2(d, 0x0009); u2(d, 18); u2(d, 19); u2(d, 0);
        }
        switch (attrMode) {
            case 0:
                u2(d, 1);
                u2(d, 3); u4(d, modulePayload.length); d.write(modulePayload);
                break;
            case 1:
                u2(d, 2);
                u2(d, 3); u4(d, modulePayload.length); d.write(modulePayload);
                u2(d, 3); u4(d, modulePayload.length); d.write(modulePayload);
                break;
            case 2:
                u2(d, 0);
                break;
            case 3:
                u2(d, 2);
                u2(d, 3); u4(d, modulePayload.length); d.write(modulePayload);
                u2(d, 10); u4(d, 2); u2(d, 11);   // SourceFile allowed
                break;
            case 4:
                u2(d, 2);
                u2(d, 3); u4(d, modulePayload.length); d.write(modulePayload);
                u2(d, 20); u4(d, 2); u2(d, 0);    // ConstantValue disallowed
                break;
        }
        return o.toByteArray();
    }

    static ModuleDescriptor read(byte[] bytes) {
        return ModuleDescriptor.read(ByteBuffer.wrap(bytes));
    }

    static void expectInvalid(byte[] bytes, String msgPart, String what) {
        try {
            read(bytes);
            check(false, what + " accepted");
        } catch (InvalidModuleDescriptorException e) {
            check(e.getMessage() != null && e.getMessage().contains(msgPart),
                    what + " message contains '" + msgPart + "', got: " + e.getMessage());
        }
    }

    public static void main(String[] args) throws Exception {
        // Positive control: a well-formed module-info with an export.
        ModuleDescriptor md = read(moduleInfo(71, 0x8000, false, false, false, false, 0));
        check("m".equals(md.name()), "module name m, got " + md.name());
        check(md.requires().size() == 1
                && md.requires().iterator().next().name().equals("java.base"),
                "requires java.base: " + md.requires());
        check(md.exports().size() == 1
                && md.exports().iterator().next().source().equals("p"),
                "exports p: " + md.exports());

        // SourceFile is one of the predefined attributes allowed in a module class file.
        ModuleDescriptor md2 = read(moduleInfo(71, 0x8000, false, false, false, false, 3));
        check("m".equals(md2.name()), "module-info with SourceFile parses");

        // major_version must be >= 53.0.
        expectInvalid(moduleInfo(52, 0x8000, false, false, false, false, 0),
                "Unsupported major.minor version 52.0", "module-info version 52.0");

        // No other flag may be set.
        expectInvalid(moduleInfo(71, 0x8001, false, false, false, false, 0),
                "access_flags should be ACC_MODULE", "ACC_MODULE|ACC_PUBLIC");

        // super_class, interfaces_count, fields_count, methods_count must be zero.
        expectInvalid(moduleInfo(71, 0x8000, true, false, false, false, 0),
                "bad #super_class", "module-info with super_class");
        expectInvalid(moduleInfo(71, 0x8000, false, true, false, false, 0),
                "Bad #interfaces", "module-info with interface");
        expectInvalid(moduleInfo(71, 0x8000, false, false, true, false, 0),
                "Bad #fields", "module-info with field");
        expectInvalid(moduleInfo(71, 0x8000, false, false, false, true, 0),
                "Bad #methods", "module-info with method");

        // Exactly one Module attribute, and only allowed predefined attributes.
        expectInvalid(moduleInfo(71, 0x8000, false, false, false, false, 2),
                "Module attribute not found", "module-info without Module attribute");
        expectInvalid(moduleInfo(71, 0x8000, false, false, false, false, 1),
                "More than one Module attribute", "module-info with two Module attributes");
        expectInvalid(moduleInfo(71, 0x8000, false, false, false, false, 4),
                "ConstantValue attribute not allowed", "module-info with ConstantValue attribute");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
