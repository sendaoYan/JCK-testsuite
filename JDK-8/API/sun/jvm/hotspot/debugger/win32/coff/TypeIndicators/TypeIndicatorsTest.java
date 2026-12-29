/*
 * @test
 * @summary sun.jvm.hotspot.debugger.win32.coff.TypeIndicators conformance: hierarchy and declared members via reflection.
 * @run main TypeIndicatorsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class TypeIndicatorsTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); passed++; }
    static Class<?> load(String n) throws Exception {
        try { return Class.forName(n, false, null); } catch (Throwable t) {}
        try { return Class.forName(n, false, ClassLoader.getSystemClassLoader()); } catch (Throwable t) {}
        File jdk = new File(System.getProperty("java.home")).getParentFile();
        File sa = new File(new File(jdk, "lib"), "sa-jdi.jar");
        return Class.forName(n, false, new URLClassLoader(new URL[]{sa.toURI().toURL()}, ClassLoader.getSystemClassLoader()));
    }
    static boolean hasCtor(Class<?> c, String... p) {
        for (Constructor<?> k : c.getDeclaredConstructors()) {
            if (k.isSynthetic()) continue;
            Class<?>[] a = k.getParameterTypes();
            if (a.length != p.length) continue;
            boolean ok = true;
            for (int i = 0; i < a.length; i++) if (!a[i].getName().equals(p[i])) { ok = false; break; }
            if (ok) return true;
        }
        return false;
    }
    public static void main(String[] args) throws Exception {
        Class<?> c = load("sun.jvm.hotspot.debugger.win32.coff.TypeIndicators");
        check(c.getName().equals("sun.jvm.hotspot.debugger.win32.coff.TypeIndicators"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("IMAGE_REL_ALPHA_ABSOLUTE"), "declares field IMAGE_REL_ALPHA_ABSOLUTE");
        check(fs.contains("IMAGE_REL_ALPHA_BRADDR"), "declares field IMAGE_REL_ALPHA_BRADDR");
        check(fs.contains("IMAGE_REL_ALPHA_GPDISP"), "declares field IMAGE_REL_ALPHA_GPDISP");
        check(fs.contains("IMAGE_REL_ALPHA_GPREL32"), "declares field IMAGE_REL_ALPHA_GPREL32");
        check(fs.contains("IMAGE_REL_ALPHA_GPRELHI"), "declares field IMAGE_REL_ALPHA_GPRELHI");
        check(fs.contains("IMAGE_REL_ALPHA_GPRELLO"), "declares field IMAGE_REL_ALPHA_GPRELLO");
        check(fs.contains("IMAGE_REL_ALPHA_HINT"), "declares field IMAGE_REL_ALPHA_HINT");
        check(fs.contains("IMAGE_REL_ALPHA_INLINE_REFLONG"), "declares field IMAGE_REL_ALPHA_INLINE_REFLONG");
        check(fs.contains("IMAGE_REL_ALPHA_LITERAL"), "declares field IMAGE_REL_ALPHA_LITERAL");
        check(fs.contains("IMAGE_REL_ALPHA_LITUSE"), "declares field IMAGE_REL_ALPHA_LITUSE");
        check(fs.contains("IMAGE_REL_ALPHA_MATCH"), "declares field IMAGE_REL_ALPHA_MATCH");
        check(fs.contains("IMAGE_REL_ALPHA_PAIR"), "declares field IMAGE_REL_ALPHA_PAIR");
        check(fs.contains("IMAGE_REL_ALPHA_REFHI"), "declares field IMAGE_REL_ALPHA_REFHI");
        check(fs.contains("IMAGE_REL_ALPHA_REFLO"), "declares field IMAGE_REL_ALPHA_REFLO");
        check(fs.contains("IMAGE_REL_ALPHA_REFLONG"), "declares field IMAGE_REL_ALPHA_REFLONG");
        check(fs.contains("IMAGE_REL_ALPHA_REFLONGNB"), "declares field IMAGE_REL_ALPHA_REFLONGNB");
        check(fs.contains("IMAGE_REL_ALPHA_REFQ1"), "declares field IMAGE_REL_ALPHA_REFQ1");
        check(fs.contains("IMAGE_REL_ALPHA_REFQ2"), "declares field IMAGE_REL_ALPHA_REFQ2");
        check(fs.contains("IMAGE_REL_ALPHA_REFQ3"), "declares field IMAGE_REL_ALPHA_REFQ3");
        check(fs.contains("IMAGE_REL_ALPHA_REFQUAD"), "declares field IMAGE_REL_ALPHA_REFQUAD");
        check(fs.contains("IMAGE_REL_ALPHA_SECREL"), "declares field IMAGE_REL_ALPHA_SECREL");
        check(fs.contains("IMAGE_REL_ALPHA_SECRELHI"), "declares field IMAGE_REL_ALPHA_SECRELHI");
        check(fs.contains("IMAGE_REL_ALPHA_SECRELLO"), "declares field IMAGE_REL_ALPHA_SECRELLO");
        check(fs.contains("IMAGE_REL_ALPHA_SECTION"), "declares field IMAGE_REL_ALPHA_SECTION");
        check(fs.contains("IMAGE_REL_ARM_ABSOLUTE"), "declares field IMAGE_REL_ARM_ABSOLUTE");
        check(fs.contains("IMAGE_REL_ARM_ADDR32"), "declares field IMAGE_REL_ARM_ADDR32");
        check(fs.contains("IMAGE_REL_ARM_ADDR32NB"), "declares field IMAGE_REL_ARM_ADDR32NB");
        check(fs.contains("IMAGE_REL_ARM_BRANCH11"), "declares field IMAGE_REL_ARM_BRANCH11");
        check(fs.contains("IMAGE_REL_ARM_BRANCH24"), "declares field IMAGE_REL_ARM_BRANCH24");
        check(fs.contains("IMAGE_REL_ARM_SECREL"), "declares field IMAGE_REL_ARM_SECREL");
        check(fs.contains("IMAGE_REL_ARM_SECTION"), "declares field IMAGE_REL_ARM_SECTION");
        check(fs.contains("IMAGE_REL_I386_ABSOLUTE"), "declares field IMAGE_REL_I386_ABSOLUTE");
        check(fs.contains("IMAGE_REL_I386_DIR16"), "declares field IMAGE_REL_I386_DIR16");
        check(fs.contains("IMAGE_REL_I386_DIR32"), "declares field IMAGE_REL_I386_DIR32");
        check(fs.contains("IMAGE_REL_I386_DIR32NB"), "declares field IMAGE_REL_I386_DIR32NB");
        check(fs.contains("IMAGE_REL_I386_REL16"), "declares field IMAGE_REL_I386_REL16");
        check(fs.contains("IMAGE_REL_I386_REL32"), "declares field IMAGE_REL_I386_REL32");
        check(fs.contains("IMAGE_REL_I386_SECREL"), "declares field IMAGE_REL_I386_SECREL");
        check(fs.contains("IMAGE_REL_I386_SECTION"), "declares field IMAGE_REL_I386_SECTION");
        check(fs.contains("IMAGE_REL_I386_SEG12"), "declares field IMAGE_REL_I386_SEG12");
        check(fs.contains("IMAGE_REL_MIPS_ABSOLUTE"), "declares field IMAGE_REL_MIPS_ABSOLUTE");
        check(fs.contains("IMAGE_REL_MIPS_GPREL"), "declares field IMAGE_REL_MIPS_GPREL");
        check(fs.contains("IMAGE_REL_MIPS_JMPADDR"), "declares field IMAGE_REL_MIPS_JMPADDR");
        check(fs.contains("IMAGE_REL_MIPS_JMPADDR16"), "declares field IMAGE_REL_MIPS_JMPADDR16");
        check(fs.contains("IMAGE_REL_MIPS_LITERAL"), "declares field IMAGE_REL_MIPS_LITERAL");
        check(fs.contains("IMAGE_REL_MIPS_PAIR"), "declares field IMAGE_REL_MIPS_PAIR");
        check(fs.contains("IMAGE_REL_MIPS_REFHALF"), "declares field IMAGE_REL_MIPS_REFHALF");
        check(fs.contains("IMAGE_REL_MIPS_REFHI"), "declares field IMAGE_REL_MIPS_REFHI");
        check(fs.contains("IMAGE_REL_MIPS_REFLO"), "declares field IMAGE_REL_MIPS_REFLO");
        check(fs.contains("IMAGE_REL_MIPS_REFWORD"), "declares field IMAGE_REL_MIPS_REFWORD");
        check(fs.contains("IMAGE_REL_MIPS_REFWORDNB"), "declares field IMAGE_REL_MIPS_REFWORDNB");
        check(fs.contains("IMAGE_REL_MIPS_SECREL"), "declares field IMAGE_REL_MIPS_SECREL");
        check(fs.contains("IMAGE_REL_MIPS_SECRELHI"), "declares field IMAGE_REL_MIPS_SECRELHI");
        check(fs.contains("IMAGE_REL_MIPS_SECRELLO"), "declares field IMAGE_REL_MIPS_SECRELLO");
        check(fs.contains("IMAGE_REL_MIPS_SECTION"), "declares field IMAGE_REL_MIPS_SECTION");
        check(fs.contains("IMAGE_REL_PPC_ABSOLUTE"), "declares field IMAGE_REL_PPC_ABSOLUTE");
        check(fs.contains("IMAGE_REL_PPC_ADDR14"), "declares field IMAGE_REL_PPC_ADDR14");
        check(fs.contains("IMAGE_REL_PPC_ADDR16"), "declares field IMAGE_REL_PPC_ADDR16");
        check(fs.contains("IMAGE_REL_PPC_ADDR24"), "declares field IMAGE_REL_PPC_ADDR24");
        check(fs.contains("IMAGE_REL_PPC_ADDR32"), "declares field IMAGE_REL_PPC_ADDR32");
        check(fs.contains("IMAGE_REL_PPC_ADDR32NB"), "declares field IMAGE_REL_PPC_ADDR32NB");
        check(fs.contains("IMAGE_REL_PPC_ADDR64"), "declares field IMAGE_REL_PPC_ADDR64");
        check(fs.contains("IMAGE_REL_PPC_GPREL"), "declares field IMAGE_REL_PPC_GPREL");
        check(fs.contains("IMAGE_REL_PPC_PAIR"), "declares field IMAGE_REL_PPC_PAIR");
        check(fs.contains("IMAGE_REL_PPC_REFHI"), "declares field IMAGE_REL_PPC_REFHI");
        check(fs.contains("IMAGE_REL_PPC_REFLO"), "declares field IMAGE_REL_PPC_REFLO");
        check(fs.contains("IMAGE_REL_PPC_REL14"), "declares field IMAGE_REL_PPC_REL14");
        check(fs.contains("IMAGE_REL_PPC_REL24"), "declares field IMAGE_REL_PPC_REL24");
        check(fs.contains("IMAGE_REL_PPC_SECREL"), "declares field IMAGE_REL_PPC_SECREL");
        check(fs.contains("IMAGE_REL_PPC_SECREL16"), "declares field IMAGE_REL_PPC_SECREL16");
        check(fs.contains("IMAGE_REL_PPC_SECRELHI"), "declares field IMAGE_REL_PPC_SECRELHI");
        check(fs.contains("IMAGE_REL_PPC_SECRELLO"), "declares field IMAGE_REL_PPC_SECRELLO");
        check(fs.contains("IMAGE_REL_PPC_SECTION"), "declares field IMAGE_REL_PPC_SECTION");
        check(fs.contains("IMAGE_REL_SH3_ABSOLUTE"), "declares field IMAGE_REL_SH3_ABSOLUTE");
        check(fs.contains("IMAGE_REL_SH3_DIRECT16"), "declares field IMAGE_REL_SH3_DIRECT16");
        check(fs.contains("IMAGE_REL_SH3_DIRECT32"), "declares field IMAGE_REL_SH3_DIRECT32");
        check(fs.contains("IMAGE_REL_SH3_DIRECT32_NB"), "declares field IMAGE_REL_SH3_DIRECT32_NB");
        check(fs.contains("IMAGE_REL_SH3_DIRECT4"), "declares field IMAGE_REL_SH3_DIRECT4");
        check(fs.contains("IMAGE_REL_SH3_DIRECT4_LONG"), "declares field IMAGE_REL_SH3_DIRECT4_LONG");
        check(fs.contains("IMAGE_REL_SH3_DIRECT4_WORD"), "declares field IMAGE_REL_SH3_DIRECT4_WORD");
        check(fs.contains("IMAGE_REL_SH3_DIRECT8"), "declares field IMAGE_REL_SH3_DIRECT8");
        check(fs.contains("IMAGE_REL_SH3_DIRECT8_LONG"), "declares field IMAGE_REL_SH3_DIRECT8_LONG");
        check(fs.contains("IMAGE_REL_SH3_DIRECT8_WORD"), "declares field IMAGE_REL_SH3_DIRECT8_WORD");
        check(fs.contains("IMAGE_REL_SH3_PCREL12_WORD"), "declares field IMAGE_REL_SH3_PCREL12_WORD");
        check(fs.contains("IMAGE_REL_SH3_PCREL8_LONG"), "declares field IMAGE_REL_SH3_PCREL8_LONG");
        check(fs.contains("IMAGE_REL_SH3_PCREL8_WORD"), "declares field IMAGE_REL_SH3_PCREL8_WORD");
        check(fs.contains("IMAGE_REL_SH3_SECREL"), "declares field IMAGE_REL_SH3_SECREL");
        check(fs.contains("IMAGE_REL_SH3_SECTION"), "declares field IMAGE_REL_SH3_SECTION");
        check(fs.contains("IMAGE_REL_SH3_SIZEOF_SECTION"), "declares field IMAGE_REL_SH3_SIZEOF_SECTION");
        check(fs.contains("IMAGE_REL_SH3_STARTOF_SECTION"), "declares field IMAGE_REL_SH3_STARTOF_SECTION");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
