/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.model.Message conformance: hierarchy and declared members via reflection.
 * @run main MessageTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class MessageTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.model.Message");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.model.Message"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.processor.model.ModelObject"), "superclass com.sun.tools.internal.ws.processor.model.ModelObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addAttachmentBlock"), "declares addAttachmentBlock");
        check(ms.contains("addBodyBlock"), "declares addBodyBlock");
        check(ms.contains("addHeaderBlock"), "declares addHeaderBlock");
        check(ms.contains("addParameter"), "declares addParameter");
        check(ms.contains("addUnboundBlock"), "declares addUnboundBlock");
        check(ms.contains("getAllBlocks"), "declares getAllBlocks");
        check(ms.contains("getAttachmentBlockCount"), "declares getAttachmentBlockCount");
        check(ms.contains("getAttachmentBlocks"), "declares getAttachmentBlocks");
        check(ms.contains("getAttachmentBlocksMap"), "declares getAttachmentBlocksMap");
        check(ms.contains("getBodyBlockCount"), "declares getBodyBlockCount");
        check(ms.contains("getBodyBlocks"), "declares getBodyBlocks");
        check(ms.contains("getBodyBlocksMap"), "declares getBodyBlocksMap");
        check(ms.contains("getHeaderBlockCollection"), "declares getHeaderBlockCollection");
        check(ms.contains("getHeaderBlockCount"), "declares getHeaderBlockCount");
        check(ms.contains("getHeaderBlocks"), "declares getHeaderBlocks");
        check(ms.contains("getHeaderBlocksMap"), "declares getHeaderBlocksMap");
        check(ms.contains("getParameterByName"), "declares getParameterByName");
        check(ms.contains("getParameters"), "declares getParameters");
        check(ms.contains("getParametersList"), "declares getParametersList");
        check(ms.contains("getUnboundBlocks"), "declares getUnboundBlocks");
        check(ms.contains("getUnboundBlocksCount"), "declares getUnboundBlocksCount");
        check(ms.contains("getUnboundBlocksMap"), "declares getUnboundBlocksMap");
        check(ms.contains("initializeParametersByName"), "declares initializeParametersByName");
        check(ms.contains("isBodyEmpty"), "declares isBodyEmpty");
        check(ms.contains("isBodyEncoded"), "declares isBodyEncoded");
        check(ms.contains("setAttachmentBlocksMap"), "declares setAttachmentBlocksMap");
        check(ms.contains("setBodyBlocksMap"), "declares setBodyBlocksMap");
        check(ms.contains("setHeaderBlocksMap"), "declares setHeaderBlocksMap");
        check(ms.contains("setParametersList"), "declares setParametersList");
        check(ms.contains("setUnboundBlocksMap"), "declares setUnboundBlocksMap");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_attachmentBlocks"), "declares field _attachmentBlocks");
        check(fs.contains("_bodyBlocks"), "declares field _bodyBlocks");
        check(fs.contains("_headerBlocks"), "declares field _headerBlocks");
        check(fs.contains("_parameters"), "declares field _parameters");
        check(fs.contains("_parametersByName"), "declares field _parametersByName");
        check(fs.contains("_unboundBlocks"), "declares field _unboundBlocks");
        check(hasCtor(c, "com.sun.tools.internal.ws.wsdl.document.Message", "com.sun.tools.internal.ws.wscompile.ErrorReceiver"), "declares ctor(com.sun.tools.internal.ws.wsdl.document.Message,com.sun.tools.internal.ws.wscompile.ErrorReceiver)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
