/*
 * @test
 * @summary jdk.nashorn.internal.runtime.regexp.joni.Syntax conformance: hierarchy and declared members via reflection.
 * @run main SyntaxTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SyntaxTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.regexp.joni.Syntax");
        check(c.getName().equals("jdk.nashorn.internal.runtime.regexp.joni.Syntax"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.runtime.regexp.joni.constants.SyntaxProperties"), "implements jdk.nashorn.internal.runtime.regexp.joni.constants.SyntaxProperties");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("allowDoubleRangeOpInCC"), "declares allowDoubleRangeOpInCC");
        check(ms.contains("allowEmptyRangeInCC"), "declares allowEmptyRangeInCC");
        check(ms.contains("allowIntervalLowAbbrev"), "declares allowIntervalLowAbbrev");
        check(ms.contains("allowInvalidInterval"), "declares allowInvalidInterval");
        check(ms.contains("allowMultiplexDefinitionName"), "declares allowMultiplexDefinitionName");
        check(ms.contains("allowUnmatchedCloseSubexp"), "declares allowUnmatchedCloseSubexp");
        check(ms.contains("backSlashEscapeInCC"), "declares backSlashEscapeInCC");
        check(ms.contains("captureOnlyNamedGroup"), "declares captureOnlyNamedGroup");
        check(ms.contains("contextIndepRepeatOps"), "declares contextIndepRepeatOps");
        check(ms.contains("contextInvalidRepeatOps"), "declares contextInvalidRepeatOps");
        check(ms.contains("differentLengthAltLookBehind"), "declares differentLengthAltLookBehind");
        check(ms.contains("fixedIntervalIsGreedyOnly"), "declares fixedIntervalIsGreedyOnly");
        check(ms.contains("isBehavior"), "declares isBehavior");
        check(ms.contains("isOp"), "declares isOp");
        check(ms.contains("isOp2"), "declares isOp2");
        check(ms.contains("notNewlineInNegativeCC"), "declares notNewlineInNegativeCC");
        check(ms.contains("op2AtMarkCaptureHistory"), "declares op2AtMarkCaptureHistory");
        check(ms.contains("op2CClassSetOp"), "declares op2CClassSetOp");
        check(ms.contains("op2EscCapitalCBarControl"), "declares op2EscCapitalCBarControl");
        check(ms.contains("op2EscCapitalMBarMeta"), "declares op2EscCapitalMBarMeta");
        check(ms.contains("op2EscCapitalQQuote"), "declares op2EscCapitalQQuote");
        check(ms.contains("op2EscGSubexpCall"), "declares op2EscGSubexpCall");
        check(ms.contains("op2EscGnuBufAnchor"), "declares op2EscGnuBufAnchor");
        check(ms.contains("op2EscHXDigit"), "declares op2EscHXDigit");
        check(ms.contains("op2EscKNamedBackref"), "declares op2EscKNamedBackref");
        check(ms.contains("op2EscPBraceCharProperty"), "declares op2EscPBraceCharProperty");
        check(ms.contains("op2EscPBraceCircumflexNot"), "declares op2EscPBraceCircumflexNot");
        check(ms.contains("op2EscUHex4"), "declares op2EscUHex4");
        check(ms.contains("op2EscVVtab"), "declares op2EscVVtab");
        check(ms.contains("op2IneffectiveEscape"), "declares op2IneffectiveEscape");
        check(ms.contains("op2OptionPerl"), "declares op2OptionPerl");
        check(ms.contains("op2OptionRuby"), "declares op2OptionRuby");
        check(ms.contains("op2PlusPossessiveInterval"), "declares op2PlusPossessiveInterval");
        check(ms.contains("op2PlusPossessiveRepeat"), "declares op2PlusPossessiveRepeat");
        check(ms.contains("op2QMarkGroupEffect"), "declares op2QMarkGroupEffect");
        check(ms.contains("op2QMarkLtNamedGroup"), "declares op2QMarkLtNamedGroup");
        check(ms.contains("opAsteriskZeroInf"), "declares opAsteriskZeroInf");
        check(ms.contains("opBraceInterval"), "declares opBraceInterval");
        check(ms.contains("opBracketCC"), "declares opBracketCC");
        check(ms.contains("opDecimalBackref"), "declares opDecimalBackref");
        check(ms.contains("opDotAnyChar"), "declares opDotAnyChar");
        check(ms.contains("opEscAZBufAnchor"), "declares opEscAZBufAnchor");
        check(ms.contains("opEscAsteriskZeroInf"), "declares opEscAsteriskZeroInf");
        check(ms.contains("opEscBWordBound"), "declares opEscBWordBound");
        check(ms.contains("opEscBraceInterval"), "declares opEscBraceInterval");
        check(ms.contains("opEscCControl"), "declares opEscCControl");
        check(ms.contains("opEscCapitalGBeginAnchor"), "declares opEscCapitalGBeginAnchor");
        check(ms.contains("opEscControlChars"), "declares opEscControlChars");
        check(ms.contains("opEscDDigit"), "declares opEscDDigit");
        check(ms.contains("opEscLParenSubexp"), "declares opEscLParenSubexp");
        check(ms.contains("opEscLtGtWordBeginEnd"), "declares opEscLtGtWordBeginEnd");
        check(ms.contains("opEscOctal3"), "declares opEscOctal3");
        check(ms.contains("opEscPlusOneInf"), "declares opEscPlusOneInf");
        check(ms.contains("opEscQMarkZeroOne"), "declares opEscQMarkZeroOne");
        check(ms.contains("opEscSWhiteSpace"), "declares opEscSWhiteSpace");
        check(ms.contains("opEscVBarAlt"), "declares opEscVBarAlt");
        check(ms.contains("opEscWWord"), "declares opEscWWord");
        check(ms.contains("opEscXBraceHex8"), "declares opEscXBraceHex8");
        check(ms.contains("opEscXHex2"), "declares opEscXHex2");
        check(ms.contains("opLParenSubexp"), "declares opLParenSubexp");
        check(ms.contains("opLineAnchor"), "declares opLineAnchor");
        check(ms.contains("opPlusOneInf"), "declares opPlusOneInf");
        check(ms.contains("opPosixBracket"), "declares opPosixBracket");
        check(ms.contains("opQMarkNonGreedy"), "declares opQMarkNonGreedy");
        check(ms.contains("opQMarkZeroOne"), "declares opQMarkZeroOne");
        check(ms.contains("opVBarAlt"), "declares opVBarAlt");
        check(ms.contains("opVariableMetaCharacters"), "declares opVariableMetaCharacters");
        check(ms.contains("strictCheckBackref"), "declares strictCheckBackref");
        check(ms.contains("warnCCOpNotEscaped"), "declares warnCCOpNotEscaped");
        check(ms.contains("warnReduntantNestedRepeat"), "declares warnReduntantNestedRepeat");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ASIS"), "declares field ASIS");
        check(fs.contains("DEFAULT"), "declares field DEFAULT");
        check(fs.contains("Emacs"), "declares field Emacs");
        check(fs.contains("GnuRegex"), "declares field GnuRegex");
        check(fs.contains("Grep"), "declares field Grep");
        check(fs.contains("JAVASCRIPT"), "declares field JAVASCRIPT");
        check(fs.contains("Java"), "declares field Java");
        check(fs.contains("Perl"), "declares field Perl");
        check(fs.contains("PerlNG"), "declares field PerlNG");
        check(fs.contains("PosixBasic"), "declares field PosixBasic");
        check(fs.contains("PosixExtended"), "declares field PosixExtended");
        check(fs.contains("RUBY"), "declares field RUBY");
        check(fs.contains("behavior"), "declares field behavior");
        check(fs.contains("metaCharTable"), "declares field metaCharTable");
        check(fs.contains("op"), "declares field op");
        check(fs.contains("op2"), "declares field op2");
        check(fs.contains("options"), "declares field options");
        check(hasCtor(c, "int", "int", "int", "int", "jdk.nashorn.internal.runtime.regexp.joni.Syntax$MetaCharTable"), "declares ctor(int,int,int,int,jdk.nashorn.internal.runtime.regexp.joni.Syntax$MetaCharTable)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
