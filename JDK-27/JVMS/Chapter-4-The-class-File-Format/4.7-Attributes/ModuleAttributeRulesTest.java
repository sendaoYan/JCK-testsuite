/*
 * @test
 * @summary JVMS 4.7.25: requires_count is 0 for java.base and >= 1 otherwise;
 *          a non-java.base module has exactly one java.base requires entry
 *          without ACC_SYNTHETIC and (at >= 54.0) without ACC_STATIC_PHASE;
 *          requires/exports/opens/uses/provides index types and uniqueness,
 *          opens_count 0 for an open module, and provides_with_count nonzero
 *          are enforced by ModuleDescriptor.read().
 * @run main ModuleAttributeRulesTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.lang.module.InvalidModuleDescriptorException;
import java.lang.module.ModuleDescriptor;
import java.nio.ByteBuffer;

public class ModuleAttributeRulesTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // Fixed CP (#1..#17):
    // #1 Utf8 module-info, #2 Class module-info, #3 Utf8 Module, #4 Utf8 m,
    // #5 Module m, #6 Utf8 java.base, #7 Module java.base, #8 Utf8 p,
    // #9 Package p, #10 Utf8 java/lang/Runnable, #11 Class Runnable,
    // #12 Utf8 other, #13 Module other, #14 Utf8 java/lang/String,
    // #15 Class String, #16 Utf8 q, #17 Package q.
    // requires rows: {moduleIdx, flags}; exports rows: {pkgIdx, flags};
    // opens rows: {pkgIdx, flags}; provides rows: {svcIdx, implIdx...}.
    static byte[] build(int major, int moduleNameIdx, int moduleFlags,
                        int[][] requires, int[][] exports, int[][] opens,
                        int[] uses, int[][] provides) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, major);
        u2(d, 18);
        utf8(d, "module-info");          // #1
        u1(d, 7); u2(d, 1);              // #2
        utf8(d, "Module");               // #3
        utf8(d, "m");                    // #4
        u1(d, 19); u2(d, 4);             // #5 Module m
        utf8(d, "java.base");            // #6
        u1(d, 19); u2(d, 6);             // #7 Module java.base
        utf8(d, "p");                    // #8
        u1(d, 20); u2(d, 8);             // #9 Package p
        utf8(d, "java/lang/Runnable");   // #10
        u1(d, 7); u2(d, 10);             // #11 Class Runnable
        utf8(d, "other");                // #12
        u1(d, 19); u2(d, 12);            // #13 Module other
        utf8(d, "java/lang/String");     // #14
        u1(d, 7); u2(d, 14);             // #15 Class String
        utf8(d, "q");                    // #16
        u1(d, 20); u2(d, 16);            // #17 Package q

        ByteArrayOutputStream p = new ByteArrayOutputStream();
        DataOutputStream pd = new DataOutputStream(p);
        u2(pd, moduleNameIdx); u2(pd, moduleFlags); u2(pd, 0);
        u2(pd, requires.length);
        for (int[] r : requires) { u2(pd, r[0]); u2(pd, r[1]); u2(pd, 0); }
        u2(pd, exports.length);
        for (int[] e : exports) { u2(pd, e[0]); u2(pd, e[1]); u2(pd, 0); }
        u2(pd, opens.length);
        for (int[] r : opens) { u2(pd, r[0]); u2(pd, r[1]); u2(pd, 0); }
        u2(pd, uses.length);
        for (int u : uses) u2(pd, u);
        u2(pd, provides.length);
        for (int[] pr : provides) {
            u2(pd, pr[0]); u2(pd, pr.length - 1);
            for (int i = 1; i < pr.length; i++) u2(pd, pr[i]);
        }
        byte[] payload = p.toByteArray();
        u2(d, 0x8000); u2(d, 2); u2(d, 0); u2(d, 0); u2(d, 0); u2(d, 0);
        u2(d, 1);
        u2(d, 3); u4(d, payload.length); d.write(payload);
        return o.toByteArray();
    }

    static void expectInvalid(byte[] bytes, String msgPart, String what) {
        try {
            ModuleDescriptor.read(ByteBuffer.wrap(bytes));
            check(false, what + " accepted");
        } catch (InvalidModuleDescriptorException e) {
            check(e.getMessage() != null && e.getMessage().contains(msgPart),
                    what + " message contains '" + msgPart + "', got: " + e.getMessage());
        }
    }

    static final int M = 5, BASE = 7, OTHER = 13, PKG_P = 9, PKG_Q = 17,
                     RUN = 11, STR = 15;

    public static void main(String[] args) throws Exception {
        int[][] baseReq = {{BASE, 0x8000}};

        // Positive control and valid structural variations.
        ModuleDescriptor md = ModuleDescriptor.read(ByteBuffer.wrap(
                build(71, M, 0, baseReq, new int[][]{{PKG_P, 0}}, new int[0][],
                      new int[0], new int[0][])));
        check("m".equals(md.name()) && md.requires().size() == 1
                && md.exports().size() == 1, "valid module-info parses");
        ModuleDescriptor base = ModuleDescriptor.read(ByteBuffer.wrap(
                build(71, BASE, 0, new int[0][], new int[0][], new int[0][],
                      new int[0], new int[0][])));
        check("java.base".equals(base.name()) && base.requires().isEmpty(),
                "java.base requires_count 0 parses");
        ModuleDescriptor static53 = ModuleDescriptor.read(ByteBuffer.wrap(
                build(53, M, 0, new int[][]{{BASE, 0x8040}}, new int[0][], new int[0][],
                      new int[0], new int[0][])));
        check("m".equals(static53.name()), "static-phase java.base at 53.0 parses");
        ModuleDescriptor provides = ModuleDescriptor.read(ByteBuffer.wrap(
                build(71, M, 0, baseReq, new int[0][], new int[0][], new int[0],
                      new int[][]{{RUN, STR}})));
        check(provides.provides().size() == 1, "valid provides parses");
        ModuleDescriptor open = ModuleDescriptor.read(ByteBuffer.wrap(
                build(71, M, 0x20, baseReq, new int[0][], new int[0][], new int[0],
                      new int[0][])));
        check(open.isOpen() && open.opens().isEmpty(), "open module with opens_count 0 parses");

        // requires rules.
        expectInvalid(build(71, M, 0, new int[][]{{BASE, 0x1000}}, new int[0][],
                        new int[0][], new int[0], new int[0][]),
                "The requires entry for java.base has ACC_SYNTHETIC set",
                "java.base requires with ACC_SYNTHETIC");
        expectInvalid(build(54, M, 0, new int[][]{{BASE, 0x8040}}, new int[0][],
                        new int[0][], new int[0], new int[0][]),
                "The requires entry for java.base has ACC_STATIC_PHASE set",
                "java.base requires with ACC_STATIC_PHASE at 54.0");
        expectInvalid(build(71, M, 0, new int[0][], new int[0][], new int[0][],
                        new int[0], new int[0][]),
                "The requires table must have an entry for java.base",
                "non-java.base module without requires");
        expectInvalid(build(71, M, 0, new int[][]{{OTHER, 0}}, new int[0][],
                        new int[0][], new int[0], new int[0][]),
                "The requires table must have an entry for java.base",
                "requires other without java.base");
        expectInvalid(build(71, BASE, 0, new int[][]{{BASE, 0x8000}}, new int[0][],
                        new int[0][], new int[0], new int[0][]),
                "Dependence on self", "java.base with requires entry");
        expectInvalid(build(71, M, 0, new int[][]{{BASE, 0x8000}, {OTHER, 0}, {OTHER, 0}},
                        new int[0][], new int[0][], new int[0], new int[0][]),
                "Dependence upon other already declared", "duplicate requires");
        expectInvalid(build(71, M, 0, new int[][]{{BASE, 0x8000}, {RUN, 0}},
                        new int[0][], new int[0][], new int[0], new int[0][]),
                "CONSTANT_Module expected", "requires_index -> CONSTANT_Class");

        // module_name_index must be CONSTANT_Module.
        expectInvalid(build(71, RUN, 0, baseReq, new int[0][], new int[0][],
                        new int[0], new int[0][]),
                "CONSTANT_Module expected", "module_name_index -> CONSTANT_Class");

        // exports rules.
        expectInvalid(build(71, M, 0, baseReq, new int[][]{{RUN, 0}}, new int[0][],
                        new int[0], new int[0][]),
                "CONSTANT_Package expected", "exports_index -> CONSTANT_Class");
        expectInvalid(build(71, M, 0, baseReq, new int[][]{{PKG_P, 0}, {PKG_P, 0}},
                        new int[0][], new int[0], new int[0][]),
                "Exported package p already declared", "duplicate exports");

        // opens rules.
        expectInvalid(build(71, M, 0x20, baseReq, new int[0][],
                        new int[][]{{PKG_P, 0}}, new int[0], new int[0][]),
                "The opens table for an open module must be 0 length",
                "open module with opens entry");
        expectInvalid(build(71, M, 0, baseReq, new int[0][],
                        new int[][]{{PKG_P, 0}, {PKG_P, 0}}, new int[0], new int[0][]),
                "Open package p already declared", "duplicate opens");

        // uses/provides index types and provides_with_count.
        expectInvalid(build(71, M, 0, baseReq, new int[0][], new int[0][],
                        new int[]{PKG_P}, new int[0][]),
                "CONSTANT_Class expected", "uses_index -> CONSTANT_Package");
        expectInvalid(build(71, M, 0, baseReq, new int[0][], new int[0][],
                        new int[0], new int[][]{{PKG_P, STR}}),
                "CONSTANT_Class expected", "provides_index -> CONSTANT_Package");
        expectInvalid(build(71, M, 0, baseReq, new int[0][], new int[0][],
                        new int[0], new int[][]{{RUN}}),
                "Empty providers set", "provides_with_count 0");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
