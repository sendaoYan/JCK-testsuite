/*
 * @test
 * @summary sun.security.pkcs11.wrapper.PKCS11 conformance: hierarchy and declared members via reflection.
 * @run main PKCS11Test
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PKCS11Test {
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
        Class<?> c = load("sun.security.pkcs11.wrapper.PKCS11");
        check(c.getName().equals("sun.security.pkcs11.wrapper.PKCS11"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("C_CloseSession"), "declares C_CloseSession");
        check(ms.contains("C_CopyObject"), "declares C_CopyObject");
        check(ms.contains("C_CreateObject"), "declares C_CreateObject");
        check(ms.contains("C_Decrypt"), "declares C_Decrypt");
        check(ms.contains("C_DecryptFinal"), "declares C_DecryptFinal");
        check(ms.contains("C_DecryptInit"), "declares C_DecryptInit");
        check(ms.contains("C_DecryptUpdate"), "declares C_DecryptUpdate");
        check(ms.contains("C_DeriveKey"), "declares C_DeriveKey");
        check(ms.contains("C_DestroyObject"), "declares C_DestroyObject");
        check(ms.contains("C_DigestFinal"), "declares C_DigestFinal");
        check(ms.contains("C_DigestInit"), "declares C_DigestInit");
        check(ms.contains("C_DigestKey"), "declares C_DigestKey");
        check(ms.contains("C_DigestSingle"), "declares C_DigestSingle");
        check(ms.contains("C_DigestUpdate"), "declares C_DigestUpdate");
        check(ms.contains("C_Encrypt"), "declares C_Encrypt");
        check(ms.contains("C_EncryptFinal"), "declares C_EncryptFinal");
        check(ms.contains("C_EncryptInit"), "declares C_EncryptInit");
        check(ms.contains("C_EncryptUpdate"), "declares C_EncryptUpdate");
        check(ms.contains("C_Finalize"), "declares C_Finalize");
        check(ms.contains("C_FindObjects"), "declares C_FindObjects");
        check(ms.contains("C_FindObjectsFinal"), "declares C_FindObjectsFinal");
        check(ms.contains("C_FindObjectsInit"), "declares C_FindObjectsInit");
        check(ms.contains("C_GenerateKey"), "declares C_GenerateKey");
        check(ms.contains("C_GenerateKeyPair"), "declares C_GenerateKeyPair");
        check(ms.contains("C_GenerateRandom"), "declares C_GenerateRandom");
        check(ms.contains("C_GetAttributeValue"), "declares C_GetAttributeValue");
        check(ms.contains("C_GetInfo"), "declares C_GetInfo");
        check(ms.contains("C_GetMechanismInfo"), "declares C_GetMechanismInfo");
        check(ms.contains("C_GetMechanismList"), "declares C_GetMechanismList");
        check(ms.contains("C_GetOperationState"), "declares C_GetOperationState");
        check(ms.contains("C_GetSessionInfo"), "declares C_GetSessionInfo");
        check(ms.contains("C_GetSlotInfo"), "declares C_GetSlotInfo");
        check(ms.contains("C_GetSlotList"), "declares C_GetSlotList");
        check(ms.contains("C_GetTokenInfo"), "declares C_GetTokenInfo");
        check(ms.contains("C_Initialize"), "declares C_Initialize");
        check(ms.contains("C_Login"), "declares C_Login");
        check(ms.contains("C_Logout"), "declares C_Logout");
        check(ms.contains("C_OpenSession"), "declares C_OpenSession");
        check(ms.contains("C_SeedRandom"), "declares C_SeedRandom");
        check(ms.contains("C_SetAttributeValue"), "declares C_SetAttributeValue");
        check(ms.contains("C_SetOperationState"), "declares C_SetOperationState");
        check(ms.contains("C_Sign"), "declares C_Sign");
        check(ms.contains("C_SignFinal"), "declares C_SignFinal");
        check(ms.contains("C_SignInit"), "declares C_SignInit");
        check(ms.contains("C_SignRecover"), "declares C_SignRecover");
        check(ms.contains("C_SignRecoverInit"), "declares C_SignRecoverInit");
        check(ms.contains("C_SignUpdate"), "declares C_SignUpdate");
        check(ms.contains("C_UnwrapKey"), "declares C_UnwrapKey");
        check(ms.contains("C_Verify"), "declares C_Verify");
        check(ms.contains("C_VerifyFinal"), "declares C_VerifyFinal");
        check(ms.contains("C_VerifyInit"), "declares C_VerifyInit");
        check(ms.contains("C_VerifyRecover"), "declares C_VerifyRecover");
        check(ms.contains("C_VerifyRecoverInit"), "declares C_VerifyRecoverInit");
        check(ms.contains("C_VerifyUpdate"), "declares C_VerifyUpdate");
        check(ms.contains("C_WrapKey"), "declares C_WrapKey");
        check(ms.contains("connect"), "declares connect");
        check(ms.contains("createNativeKey"), "declares createNativeKey");
        check(ms.contains("disconnect"), "declares disconnect");
        check(ms.contains("finalize"), "declares finalize");
        check(ms.contains("finalizeLibrary"), "declares finalizeLibrary");
        check(ms.contains("freeMechanism"), "declares freeMechanism");
        check(ms.contains("getInstance"), "declares getInstance");
        check(ms.contains("getNativeKeyInfo"), "declares getNativeKeyInfo");
        check(ms.contains("initializeLibrary"), "declares initializeLibrary");
        check(ms.contains("loadNative"), "declares loadNative");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("PKCS11_WRAPPER"), "declares field PKCS11_WRAPPER");
        check(fs.contains("moduleMap"), "declares field moduleMap");
        check(fs.contains("pNativeData"), "declares field pNativeData");
        check(fs.contains("pkcs11ModulePath"), "declares field pkcs11ModulePath");
        check(hasCtor(c, "java.lang.String", "java.lang.String"), "declares ctor(java.lang.String,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
