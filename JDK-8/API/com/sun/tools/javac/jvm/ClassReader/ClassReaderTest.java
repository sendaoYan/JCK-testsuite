/*
 * @test
 * @summary com.sun.tools.javac.jvm.ClassReader conformance: hierarchy and declared members via reflection.
 * @run main ClassReaderTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ClassReaderTest {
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
        Class<?> c = load("com.sun.tools.javac.jvm.ClassReader");
        check(c.getName().equals("com.sun.tools.javac.jvm.ClassReader"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("adjustClassFlags"), "declares adjustClassFlags");
        check(ms.contains("adjustFieldFlags"), "declares adjustFieldFlags");
        check(ms.contains("adjustMethodFlags"), "declares adjustMethodFlags");
        check(ms.contains("adjustMethodParams"), "declares adjustMethodParams");
        check(ms.contains("attachAnnotationDefault"), "declares attachAnnotationDefault");
        check(ms.contains("attachAnnotations"), "declares attachAnnotations");
        check(ms.contains("attachParameterAnnotations"), "declares attachParameterAnnotations");
        check(ms.contains("attachTypeAnnotations"), "declares attachTypeAnnotations");
        check(ms.contains("badClassFile"), "declares badClassFile");
        check(ms.contains("classSigToType"), "declares classSigToType");
        check(ms.contains("complete"), "declares complete");
        check(ms.contains("completeEnclosing"), "declares completeEnclosing");
        check(ms.contains("completeOwners"), "declares completeOwners");
        check(ms.contains("createBadClassFileDiagnostic"), "declares createBadClassFileDiagnostic");
        check(ms.contains("defineClass"), "declares defineClass");
        check(ms.contains("ensureCapacity"), "declares ensureCapacity");
        check(ms.contains("enterClass"), "declares enterClass");
        check(ms.contains("enterMember"), "declares enterMember");
        check(ms.contains("enterPackage"), "declares enterPackage");
        check(ms.contains("enterTypevars"), "declares enterTypevars");
        check(ms.contains("extraFileActions"), "declares extraFileActions");
        check(ms.contains("fillIn"), "declares fillIn");
        check(ms.contains("findMethod"), "declares findMethod");
        check(ms.contains("findTypeVar"), "declares findTypeVar");
        check(ms.contains("getChar"), "declares getChar");
        check(ms.contains("getDouble"), "declares getDouble");
        check(ms.contains("getFloat"), "declares getFloat");
        check(ms.contains("getInt"), "declares getInt");
        check(ms.contains("getLong"), "declares getLong");
        check(ms.contains("getPackageFileKinds"), "declares getPackageFileKinds");
        check(ms.contains("includeClassFile"), "declares includeClassFile");
        check(ms.contains("indexPool"), "declares indexPool");
        check(ms.contains("init"), "declares init");
        check(ms.contains("initAttributeReaders"), "declares initAttributeReaders");
        check(ms.contains("initParameterNames"), "declares initParameterNames");
        check(ms.contains("instance"), "declares instance");
        check(ms.contains("isAsciiDigit"), "declares isAsciiDigit");
        check(ms.contains("isSameBinaryType"), "declares isSameBinaryType");
        check(ms.contains("loadClass"), "declares loadClass");
        check(ms.contains("newCompletionFailure"), "declares newCompletionFailure");
        check(ms.contains("nextByte"), "declares nextByte");
        check(ms.contains("nextChar"), "declares nextChar");
        check(ms.contains("nextInt"), "declares nextInt");
        check(ms.contains("packageExists"), "declares packageExists");
        check(ms.contains("preferredFileObject"), "declares preferredFileObject");
        check(ms.contains("printCCF"), "declares printCCF");
        check(ms.contains("readAttributeValue"), "declares readAttributeValue");
        check(ms.contains("readAttrs"), "declares readAttrs");
        check(ms.contains("readClass"), "declares readClass");
        check(ms.contains("readClassAttrs"), "declares readClassAttrs");
        check(ms.contains("readClassFile"), "declares readClassFile");
        check(ms.contains("readClassOrType"), "declares readClassOrType");
        check(ms.contains("readClassSymbol"), "declares readClassSymbol");
        check(ms.contains("readCode"), "declares readCode");
        check(ms.contains("readCompoundAnnotation"), "declares readCompoundAnnotation");
        check(ms.contains("readEnclosingMethodAttr"), "declares readEnclosingMethodAttr");
        check(ms.contains("readEnumType"), "declares readEnumType");
        check(ms.contains("readField"), "declares readField");
        check(ms.contains("readInnerClasses"), "declares readInnerClasses");
        check(ms.contains("readInputStream"), "declares readInputStream");
        check(ms.contains("readMemberAttrs"), "declares readMemberAttrs");
        check(ms.contains("readMethod"), "declares readMethod");
        check(ms.contains("readName"), "declares readName");
        check(ms.contains("readNameAndType"), "declares readNameAndType");
        check(ms.contains("readPool"), "declares readPool");
        check(ms.contains("readPosition"), "declares readPosition");
        check(ms.contains("readType"), "declares readType");
        check(ms.contains("readTypeAnnotation"), "declares readTypeAnnotation");
        check(ms.contains("readTypeOrClassSymbol"), "declares readTypeOrClassSymbol");
        check(ms.contains("readTypeParams"), "declares readTypeParams");
        check(ms.contains("setParameterNames"), "declares setParameterNames");
        check(ms.contains("sigToType"), "declares sigToType");
        check(ms.contains("sigToTypeParam"), "declares sigToTypeParam");
        check(ms.contains("sigToTypeParams"), "declares sigToTypeParams");
        check(ms.contains("sigToTypes"), "declares sigToTypes");
        check(ms.contains("simpleBinaryName"), "declares simpleBinaryName");
        check(ms.contains("skipBytes"), "declares skipBytes");
        check(ms.contains("skipMember"), "declares skipMember");
        check(ms.contains("unrecognized"), "declares unrecognized");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CLASS_ATTRIBUTE"), "declares field CLASS_ATTRIBUTE");
        check(fs.contains("CLASS_OR_MEMBER_ATTRIBUTE"), "declares field CLASS_OR_MEMBER_ATTRIBUTE");
        check(fs.contains("INITIAL_BUFFER_SIZE"), "declares field INITIAL_BUFFER_SIZE");
        check(fs.contains("MEMBER_ATTRIBUTE"), "declares field MEMBER_ATTRIBUTE");
        check(fs.contains("allowAnnotations"), "declares field allowAnnotations");
        check(fs.contains("allowGenerics"), "declares field allowGenerics");
        check(fs.contains("allowSimplifiedVarargs"), "declares field allowSimplifiedVarargs");
        check(fs.contains("allowVarargs"), "declares field allowVarargs");
        check(fs.contains("annotate"), "declares field annotate");
        check(fs.contains("attributeReaders"), "declares field attributeReaders");
        check(fs.contains("bp"), "declares field bp");
        check(fs.contains("buf"), "declares field buf");
        check(fs.contains("cacheCompletionFailure"), "declares field cacheCompletionFailure");
        check(fs.contains("cachedCompletionFailure"), "declares field cachedCompletionFailure");
        check(fs.contains("checkClassFile"), "declares field checkClassFile");
        check(fs.contains("classReaderKey"), "declares field classReaderKey");
        check(fs.contains("classes"), "declares field classes");
        check(fs.contains("completionFailureName"), "declares field completionFailureName");
        check(fs.contains("currentClassFile"), "declares field currentClassFile");
        check(fs.contains("currentLoc"), "declares field currentLoc");
        check(fs.contains("currentOwner"), "declares field currentOwner");
        check(fs.contains("diagFactory"), "declares field diagFactory");
        check(fs.contains("fileManager"), "declares field fileManager");
        check(fs.contains("filling"), "declares field filling");
        check(fs.contains("foundTypeVariables"), "declares field foundTypeVariables");
        check(fs.contains("haveParameterNameIndices"), "declares field haveParameterNameIndices");
        check(fs.contains("lintClassfile"), "declares field lintClassfile");
        check(fs.contains("log"), "declares field log");
        check(fs.contains("majorVersion"), "declares field majorVersion");
        check(fs.contains("minorVersion"), "declares field minorVersion");
        check(fs.contains("missingTypeVariables"), "declares field missingTypeVariables");
        check(fs.contains("names"), "declares field names");
        check(fs.contains("packages"), "declares field packages");
        check(fs.contains("parameterNameIndices"), "declares field parameterNameIndices");
        check(fs.contains("poolIdx"), "declares field poolIdx");
        check(fs.contains("poolObj"), "declares field poolObj");
        check(fs.contains("preferSource"), "declares field preferSource");
        check(fs.contains("profile"), "declares field profile");
        check(fs.contains("readAllOfClassFile"), "declares field readAllOfClassFile");
        check(fs.contains("readingClassAttr"), "declares field readingClassAttr");
        check(fs.contains("saveParameterNames"), "declares field saveParameterNames");
        check(fs.contains("sawMethodParameters"), "declares field sawMethodParameters");
        check(fs.contains("sbp"), "declares field sbp");
        check(fs.contains("sigEnterPhase"), "declares field sigEnterPhase");
        check(fs.contains("siglimit"), "declares field siglimit");
        check(fs.contains("signature"), "declares field signature");
        check(fs.contains("signatureBuffer"), "declares field signatureBuffer");
        check(fs.contains("sigp"), "declares field sigp");
        check(fs.contains("sourceCompleter"), "declares field sourceCompleter");
        check(fs.contains("syms"), "declares field syms");
        check(fs.contains("thisCompleter"), "declares field thisCompleter");
        check(fs.contains("types"), "declares field types");
        check(fs.contains("typevars"), "declares field typevars");
        check(fs.contains("verbose"), "declares field verbose");
        check(fs.contains("verbosePath"), "declares field verbosePath");
        check(fs.contains("warnedAttrs"), "declares field warnedAttrs");
        check(hasCtor(c, "com.sun.tools.javac.util.Context", "boolean"), "declares ctor(com.sun.tools.javac.util.Context,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
