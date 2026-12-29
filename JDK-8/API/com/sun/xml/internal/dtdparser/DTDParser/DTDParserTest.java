/*
 * @test
 * @summary com.sun.xml.internal.dtdparser.DTDParser conformance: hierarchy and declared members via reflection.
 * @run main DTDParserTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DTDParserTest {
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
        Class<?> c = load("com.sun.xml.internal.dtdparser.DTDParser");
        check(c.getName().equals("com.sun.xml.internal.dtdparser.DTDParser"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("afterRoot"), "declares afterRoot");
        check(ms.contains("builtin"), "declares builtin");
        check(ms.contains("chooseLocale"), "declares chooseLocale");
        check(ms.contains("error"), "declares error");
        check(ms.contains("expandEntityInLiteral"), "declares expandEntityInLiteral");
        check(ms.contains("externalParameterEntity"), "declares externalParameterEntity");
        check(ms.contains("fatal"), "declares fatal");
        check(ms.contains("getColumnNumber"), "declares getColumnNumber");
        check(ms.contains("getDtdHandler"), "declares getDtdHandler");
        check(ms.contains("getEntityResolver"), "declares getEntityResolver");
        check(ms.contains("getFrequency"), "declares getFrequency");
        check(ms.contains("getLineNumber"), "declares getLineNumber");
        check(ms.contains("getLocale"), "declares getLocale");
        check(ms.contains("getMarkupDeclname"), "declares getMarkupDeclname");
        check(ms.contains("getMixed"), "declares getMixed");
        check(ms.contains("getMixedOrChildren"), "declares getMixedOrChildren");
        check(ms.contains("getNmtoken"), "declares getNmtoken");
        check(ms.contains("getPublicId"), "declares getPublicId");
        check(ms.contains("getQuotedString"), "declares getQuotedString");
        check(ms.contains("getSystemId"), "declares getSystemId");
        check(ms.contains("getc"), "declares getc");
        check(ms.contains("getcps"), "declares getcps");
        check(ms.contains("init"), "declares init");
        check(ms.contains("isXmlLang"), "declares isXmlLang");
        check(ms.contains("maybeAttlistDecl"), "declares maybeAttlistDecl");
        check(ms.contains("maybeComment"), "declares maybeComment");
        check(ms.contains("maybeConditionalSect"), "declares maybeConditionalSect");
        check(ms.contains("maybeElementDecl"), "declares maybeElementDecl");
        check(ms.contains("maybeEntityDecl"), "declares maybeEntityDecl");
        check(ms.contains("maybeExternalID"), "declares maybeExternalID");
        check(ms.contains("maybeGetName"), "declares maybeGetName");
        check(ms.contains("maybeGetNameCacheEntry"), "declares maybeGetNameCacheEntry");
        check(ms.contains("maybeMarkupDecl"), "declares maybeMarkupDecl");
        check(ms.contains("maybeNotationDecl"), "declares maybeNotationDecl");
        check(ms.contains("maybePEReference"), "declares maybePEReference");
        check(ms.contains("maybePI"), "declares maybePI");
        check(ms.contains("maybeReadAttribute"), "declares maybeReadAttribute");
        check(ms.contains("maybeTextDecl"), "declares maybeTextDecl");
        check(ms.contains("maybeWhitespace"), "declares maybeWhitespace");
        check(ms.contains("nameCharString"), "declares nameCharString");
        check(ms.contains("nextChar"), "declares nextChar");
        check(ms.contains("normalize"), "declares normalize");
        check(ms.contains("parse"), "declares parse");
        check(ms.contains("parseCharNumber"), "declares parseCharNumber");
        check(ms.contains("parseInternal"), "declares parseInternal");
        check(ms.contains("parseLiteral"), "declares parseLiteral");
        check(ms.contains("parsePublicId"), "declares parsePublicId");
        check(ms.contains("parseSystemId"), "declares parseSystemId");
        check(ms.contains("peek"), "declares peek");
        check(ms.contains("peekDeclaration"), "declares peekDeclaration");
        check(ms.contains("pushReader"), "declares pushReader");
        check(ms.contains("readEncoding"), "declares readEncoding");
        check(ms.contains("readVersion"), "declares readVersion");
        check(ms.contains("reportConnector"), "declares reportConnector");
        check(ms.contains("setDtdHandler"), "declares setDtdHandler");
        check(ms.contains("setEntityResolver"), "declares setEntityResolver");
        check(ms.contains("setLocale"), "declares setLocale");
        check(ms.contains("surrogatesToCharTmp"), "declares surrogatesToCharTmp");
        check(ms.contains("ungetc"), "declares ungetc");
        check(ms.contains("warning"), "declares warning");
        check(ms.contains("whitespace"), "declares whitespace");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("TYPE_CDATA"), "declares field TYPE_CDATA");
        check(fs.contains("TYPE_ENTITIES"), "declares field TYPE_ENTITIES");
        check(fs.contains("TYPE_ENTITY"), "declares field TYPE_ENTITY");
        check(fs.contains("TYPE_ENUMERATION"), "declares field TYPE_ENUMERATION");
        check(fs.contains("TYPE_ID"), "declares field TYPE_ID");
        check(fs.contains("TYPE_IDREF"), "declares field TYPE_IDREF");
        check(fs.contains("TYPE_IDREFS"), "declares field TYPE_IDREFS");
        check(fs.contains("TYPE_NMTOKEN"), "declares field TYPE_NMTOKEN");
        check(fs.contains("TYPE_NMTOKENS"), "declares field TYPE_NMTOKENS");
        check(fs.contains("TYPE_NOTATION"), "declares field TYPE_NOTATION");
        check(fs.contains("XmlLang"), "declares field XmlLang");
        check(fs.contains("charTmp"), "declares field charTmp");
        check(fs.contains("declaredElements"), "declares field declaredElements");
        check(fs.contains("doLexicalPE"), "declares field doLexicalPE");
        check(fs.contains("dtdHandler"), "declares field dtdHandler");
        check(fs.contains("entities"), "declares field entities");
        check(fs.contains("ids"), "declares field ids");
        check(fs.contains("in"), "declares field in");
        check(fs.contains("locale"), "declares field locale");
        check(fs.contains("messages"), "declares field messages");
        check(fs.contains("nameCache"), "declares field nameCache");
        check(fs.contains("nameTmp"), "declares field nameTmp");
        check(fs.contains("notations"), "declares field notations");
        check(fs.contains("params"), "declares field params");
        check(fs.contains("resolver"), "declares field resolver");
        check(fs.contains("strANY"), "declares field strANY");
        check(fs.contains("strEMPTY"), "declares field strEMPTY");
        check(fs.contains("strTmp"), "declares field strTmp");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
