/*
 * @test
 * @summary sun.rmi.rmic.iiop.Constants conformance: hierarchy and declared members via reflection.
 * @run main ConstantsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ConstantsTest {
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
        Class<?> c = load("sun.rmi.rmic.iiop.Constants");
        check(c.getName().equals("sun.rmi.rmic.iiop.Constants"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.rmi.rmic.Constants"), "implements sun.rmi.rmic.Constants");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("ATTRIBUTE_GET"), "declares field ATTRIBUTE_GET");
        check(fs.contains("ATTRIBUTE_GET_RW"), "declares field ATTRIBUTE_GET_RW");
        check(fs.contains("ATTRIBUTE_IS"), "declares field ATTRIBUTE_IS");
        check(fs.contains("ATTRIBUTE_IS_RW"), "declares field ATTRIBUTE_IS_RW");
        check(fs.contains("ATTRIBUTE_NONE"), "declares field ATTRIBUTE_NONE");
        check(fs.contains("ATTRIBUTE_SET"), "declares field ATTRIBUTE_SET");
        check(fs.contains("ATTRIBUTE_WIRE_PREFIX"), "declares field ATTRIBUTE_WIRE_PREFIX");
        check(fs.contains("ERROR_SUFFIX"), "declares field ERROR_SUFFIX");
        check(fs.contains("EXCEPTION_SUFFIX"), "declares field EXCEPTION_SUFFIX");
        check(fs.contains("EX_SUFFIX"), "declares field EX_SUFFIX");
        check(fs.contains("IDL_ANY"), "declares field IDL_ANY");
        check(fs.contains("IDL_BOOLEAN"), "declares field IDL_BOOLEAN");
        check(fs.contains("IDL_BOXEDIDL_MODULE"), "declares field IDL_BOXEDIDL_MODULE");
        check(fs.contains("IDL_BYTE"), "declares field IDL_BYTE");
        check(fs.contains("IDL_CHAR"), "declares field IDL_CHAR");
        check(fs.contains("IDL_CLASS"), "declares field IDL_CLASS");
        check(fs.contains("IDL_CLASS_MODULE"), "declares field IDL_CLASS_MODULE");
        check(fs.contains("IDL_CONSTANT_STRING"), "declares field IDL_CONSTANT_STRING");
        check(fs.contains("IDL_CONSTRUCTOR"), "declares field IDL_CONSTRUCTOR");
        check(fs.contains("IDL_CORBA_MODULE"), "declares field IDL_CORBA_MODULE");
        check(fs.contains("IDL_CORBA_OBJECT"), "declares field IDL_CORBA_OBJECT");
        check(fs.contains("IDL_DOUBLE"), "declares field IDL_DOUBLE");
        check(fs.contains("IDL_EXTERNALIZABLE"), "declares field IDL_EXTERNALIZABLE");
        check(fs.contains("IDL_FILE_EXTENSION"), "declares field IDL_FILE_EXTENSION");
        check(fs.contains("IDL_FLOAT"), "declares field IDL_FLOAT");
        check(fs.contains("IDL_IDLENTITY"), "declares field IDL_IDLENTITY");
        check(fs.contains("IDL_INT"), "declares field IDL_INT");
        check(fs.contains("IDL_JAVA_IO_MODULE"), "declares field IDL_JAVA_IO_MODULE");
        check(fs.contains("IDL_JAVA_LANG_MODULE"), "declares field IDL_JAVA_LANG_MODULE");
        check(fs.contains("IDL_JAVA_LANG_OBJECT"), "declares field IDL_JAVA_LANG_OBJECT");
        check(fs.contains("IDL_JAVA_RMI_MODULE"), "declares field IDL_JAVA_RMI_MODULE");
        check(fs.contains("IDL_JAVA_RMI_REMOTE"), "declares field IDL_JAVA_RMI_REMOTE");
        check(fs.contains("IDL_KEYWORDS"), "declares field IDL_KEYWORDS");
        check(fs.contains("IDL_LONG"), "declares field IDL_LONG");
        check(fs.contains("IDL_NAME_SEPARATOR"), "declares field IDL_NAME_SEPARATOR");
        check(fs.contains("IDL_ORG_OMG_CORBA_MODULE"), "declares field IDL_ORG_OMG_CORBA_MODULE");
        check(fs.contains("IDL_ORG_OMG_CORBA_PORTABLE_MODULE"), "declares field IDL_ORG_OMG_CORBA_PORTABLE_MODULE");
        check(fs.contains("IDL_REPOSITORY_ID_PREFIX"), "declares field IDL_REPOSITORY_ID_PREFIX");
        check(fs.contains("IDL_REPOSITORY_ID_VERSION"), "declares field IDL_REPOSITORY_ID_VERSION");
        check(fs.contains("IDL_SEQUENCE"), "declares field IDL_SEQUENCE");
        check(fs.contains("IDL_SEQUENCE_MODULE"), "declares field IDL_SEQUENCE_MODULE");
        check(fs.contains("IDL_SERIALIZABLE"), "declares field IDL_SERIALIZABLE");
        check(fs.contains("IDL_SHORT"), "declares field IDL_SHORT");
        check(fs.contains("IDL_STRING"), "declares field IDL_STRING");
        check(fs.contains("IDL_VOID"), "declares field IDL_VOID");
        check(fs.contains("INDENT_STEP"), "declares field INDENT_STEP");
        check(fs.contains("NAME_SEPARATOR"), "declares field NAME_SEPARATOR");
        check(fs.contains("SERIAL_VERSION_UID"), "declares field SERIAL_VERSION_UID");
        check(fs.contains("SOURCE_FILE_EXTENSION"), "declares field SOURCE_FILE_EXTENSION");
        check(fs.contains("STATUS_INVALID"), "declares field STATUS_INVALID");
        check(fs.contains("STATUS_PENDING"), "declares field STATUS_PENDING");
        check(fs.contains("STATUS_VALID"), "declares field STATUS_VALID");
        check(fs.contains("TAB_SIZE"), "declares field TAB_SIZE");
        check(fs.contains("TM_CLASS"), "declares field TM_CLASS");
        check(fs.contains("TM_COMPOUND"), "declares field TM_COMPOUND");
        check(fs.contains("TM_INNER"), "declares field TM_INNER");
        check(fs.contains("TM_INTERFACE"), "declares field TM_INTERFACE");
        check(fs.contains("TM_MASK"), "declares field TM_MASK");
        check(fs.contains("TM_NON_CONFORMING"), "declares field TM_NON_CONFORMING");
        check(fs.contains("TM_PRIMITIVE"), "declares field TM_PRIMITIVE");
        check(fs.contains("TM_SPECIAL_CLASS"), "declares field TM_SPECIAL_CLASS");
        check(fs.contains("TM_SPECIAL_INTERFACE"), "declares field TM_SPECIAL_INTERFACE");
        check(fs.contains("TYPE_ABSTRACT"), "declares field TYPE_ABSTRACT");
        check(fs.contains("TYPE_ALL"), "declares field TYPE_ALL");
        check(fs.contains("TYPE_ANY"), "declares field TYPE_ANY");
        check(fs.contains("TYPE_ARRAY"), "declares field TYPE_ARRAY");
        check(fs.contains("TYPE_BOOLEAN"), "declares field TYPE_BOOLEAN");
        check(fs.contains("TYPE_BYTE"), "declares field TYPE_BYTE");
        check(fs.contains("TYPE_CHAR"), "declares field TYPE_CHAR");
        check(fs.contains("TYPE_CORBA_OBJECT"), "declares field TYPE_CORBA_OBJECT");
        check(fs.contains("TYPE_DOUBLE"), "declares field TYPE_DOUBLE");
        check(fs.contains("TYPE_FLOAT"), "declares field TYPE_FLOAT");
        check(fs.contains("TYPE_IMPLEMENTATION"), "declares field TYPE_IMPLEMENTATION");
        check(fs.contains("TYPE_INT"), "declares field TYPE_INT");
        check(fs.contains("TYPE_JAVA_RMI_REMOTE"), "declares field TYPE_JAVA_RMI_REMOTE");
        check(fs.contains("TYPE_LONG"), "declares field TYPE_LONG");
        check(fs.contains("TYPE_MASK"), "declares field TYPE_MASK");
        check(fs.contains("TYPE_NC_CLASS"), "declares field TYPE_NC_CLASS");
        check(fs.contains("TYPE_NC_INTERFACE"), "declares field TYPE_NC_INTERFACE");
        check(fs.contains("TYPE_NONE"), "declares field TYPE_NONE");
        check(fs.contains("TYPE_REMOTE"), "declares field TYPE_REMOTE");
        check(fs.contains("TYPE_SHORT"), "declares field TYPE_SHORT");
        check(fs.contains("TYPE_STRING"), "declares field TYPE_STRING");
        check(fs.contains("TYPE_VALUE"), "declares field TYPE_VALUE");
        check(fs.contains("TYPE_VOID"), "declares field TYPE_VOID");
        check(fs.contains("idApplicationException"), "declares field idApplicationException");
        check(fs.contains("idBadMethodException"), "declares field idBadMethodException");
        check(fs.contains("idBoolean"), "declares field idBoolean");
        check(fs.contains("idBoxedIDL"), "declares field idBoxedIDL");
        check(fs.contains("idBoxedRMI"), "declares field idBoxedRMI");
        check(fs.contains("idByte"), "declares field idByte");
        check(fs.contains("idChar"), "declares field idChar");
        check(fs.contains("idClassDesc"), "declares field idClassDesc");
        check(fs.contains("idCorbaORB"), "declares field idCorbaORB");
        check(fs.contains("idCorbaObject"), "declares field idCorbaObject");
        check(fs.contains("idCorbaUserException"), "declares field idCorbaUserException");
        check(fs.contains("idDelegate"), "declares field idDelegate");
        check(fs.contains("idDouble"), "declares field idDouble");
        check(fs.contains("idExtInputStream"), "declares field idExtInputStream");
        check(fs.contains("idExtOutputStream"), "declares field idExtOutputStream");
        check(fs.contains("idFloat"), "declares field idFloat");
        check(fs.contains("idIDLEntity"), "declares field idIDLEntity");
        check(fs.contains("idInputStream"), "declares field idInputStream");
        check(fs.contains("idInt"), "declares field idInt");
        check(fs.contains("idJavaIoExternalizable"), "declares field idJavaIoExternalizable");
        check(fs.contains("idJavaIoIOException"), "declares field idJavaIoIOException");
        check(fs.contains("idLong"), "declares field idLong");
        check(fs.contains("idOutputStream"), "declares field idOutputStream");
        check(fs.contains("idPOAServantType"), "declares field idPOAServantType");
        check(fs.contains("idPortableUnknownException"), "declares field idPortableUnknownException");
        check(fs.contains("idRemarshalException"), "declares field idRemarshalException");
        check(fs.contains("idReplyHandler"), "declares field idReplyHandler");
        check(fs.contains("idShort"), "declares field idShort");
        check(fs.contains("idStubBase"), "declares field idStubBase");
        check(fs.contains("idSystemException"), "declares field idSystemException");
        check(fs.contains("idTieBase"), "declares field idTieBase");
        check(fs.contains("idTieInterface"), "declares field idTieInterface");
        check(fs.contains("idValueBase"), "declares field idValueBase");
        check(fs.contains("idVoid"), "declares field idVoid");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
