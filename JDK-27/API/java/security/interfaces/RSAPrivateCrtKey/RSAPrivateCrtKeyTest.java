/*
 * @test
 * @summary java.security.interfaces.RSAPrivateCrtKey conformance: white-box structure + black-box behavior.
 * @run main RSAPrivateCrtKeyTest
 */

import java.lang.reflect.*;
import java.io.*;
import java.math.BigInteger;
import java.security.*;
import java.security.interfaces.*;
import java.security.spec.*;
import java.util.*;
import javax.crypto.KeyAgreement;


public class RSAPrivateCrtKeyTest {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }
    static void testWhiteBox() throws Exception {
        Class<?> c = Class.forName("java.security.interfaces.RSAPrivateCrtKey");
        check(Modifier.isPublic(c.getModifiers()), "public");
        check(c.isInterface(), "is interface");
        check(c.getSuperclass() == null, "no superclass");
        checkInterfaces(c, new String[]{"java.security.interfaces.RSAPrivateKey"});
        checkMethods(c, new String[]{"getCrtCoefficient", "getPrimeExponentP", "getPrimeExponentQ", "getPrimeP", "getPrimeQ", "getPublicExponent"});
    }

    // ---- Part 2: black-box (behavioral) ----
    static void testBlackBox() throws Exception {

        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(2048);
        KeyPair kp = kpg.generateKeyPair();
        RSAPrivateCrtKey key = (RSAPrivateCrtKey) kp.getPrivate();
        check(RSAPrivateCrtKey.serialVersionUID == -5682214253527700368L, "serialVersionUID");
        check(key instanceof RSAPrivateKey && key instanceof RSAKey, "supertypes");
        // CRT fields present and mathematically consistent
        BigInteger p = key.getPrimeP(), q = key.getPrimeQ();
        check(p.bitLength() == 1024 && q.bitLength() == 1024, "half-size primes");
        check(p.isProbablePrime(64) && q.isProbablePrime(64), "both primes");
        check(key.getPublicExponent().intValue() == 65537, "standard exponent");
        check(key.getPrimeExponentP().equals(key.getPrivateExponent().mod(p.subtract(BigInteger.ONE))),
            "dP = d mod (p-1)");
        check(key.getPrimeExponentQ().equals(key.getPrivateExponent().mod(q.subtract(BigInteger.ONE))),
            "dQ = d mod (q-1)");
        check(key.getCrtCoefficient().equals(q.modInverse(p)), "qInv = q^-1 mod p");
        check(key.getModulus().equals(p.multiply(q)), "n = p*q");
        check(key.getFormat().equals("PKCS#8"), "PKCS#8 format");
        // a CRT key signs and the public half verifies
        Signature sig = Signature.getInstance("SHA256withRSA");
        sig.initSign(key);
        byte[] msg = "jck-crt".getBytes("UTF-8");
        sig.update(msg);
        byte[] s = sig.sign();
        sig.initVerify(kp.getPublic());
        sig.update(msg);
        check(sig.verify(s), "CRT key signs");
        // KeyFactory round trip from a CRT spec reproduces every field
        KeyFactory kf = KeyFactory.getInstance("RSA");
        RSAPrivateCrtKey back = (RSAPrivateCrtKey) kf.generatePrivate(new RSAPrivateCrtKeySpec(
            key.getModulus(), key.getPublicExponent(), key.getPrivateExponent(),
            p, q, key.getPrimeExponentP(), key.getPrimeExponentQ(), key.getCrtCoefficient()));
        check(back.getPrimeP().equals(p) && back.getPrimeQ().equals(q), "round trip primes");
        check(back.getCrtCoefficient().equals(key.getCrtCoefficient()), "round trip coefficient");

    }

    public static void main(String[] args) throws Exception {
        testWhiteBox();
        testBlackBox();
        testContract();
        System.out.println("PASS (" + passed + " assertions)");
    }

    // ---- Part 3: contract — record impl, lattice, serialization, equals ----
    static void testContract() throws Exception {
        // record-style minimal implementation: all seven CRT getters pass values through
        RSAPrivateCrtKey rec = new RecKey();
        check(rec.getPrimeP().equals(BigInteger.valueOf(61)), "record getPrimeP passthrough");
        check(rec.getPrimeQ().equals(BigInteger.valueOf(53)), "record getPrimeQ passthrough");
        check(rec.getPrimeExponentP().equals(BigInteger.valueOf(53)), "record dP passthrough");
        check(rec.getPrimeExponentQ().equals(BigInteger.valueOf(49)), "record dQ passthrough");
        check(rec.getCrtCoefficient().equals(BigInteger.valueOf(38)), "record qInv passthrough");
        check(rec.getPublicExponent().equals(BigInteger.valueOf(17)), "record e passthrough");
        check(rec.getModulus().equals(BigInteger.valueOf(3233)), "record modulus passthrough");

        // lattice
        check(RSAPrivateKey.class.isAssignableFrom(RSAPrivateCrtKey.class), "is an RSAPrivateKey");
        check(RSAKey.class.isAssignableFrom(RSAPrivateCrtKey.class), "is an RSAKey");
        check(PrivateKey.class.isAssignableFrom(RSAPrivateCrtKey.class), "is a PrivateKey");
        check(Key.class.isAssignableFrom(RSAPrivateCrtKey.class), "is a Key");
        check(Serializable.class.isAssignableFrom(RSAPrivateCrtKey.class), "is Serializable");

        // real key: distinct prime factors, serialization fully equal
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(2048);
        KeyPair kp = kpg.generateKeyPair();
        RSAPrivateCrtKey key = (RSAPrivateCrtKey) kp.getPrivate();
        check(!key.getPrimeP().equals(key.getPrimeQ()), "distinct primes");
        check(key.getPrimeP().isProbablePrime(64) && key.getPrimeQ().isProbablePrime(64),
                "both factors prime");
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        new ObjectOutputStream(bos).writeObject(key);
        Object copy = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray())).readObject();
        check(copy.equals(key), "serialization round-trip equals");
        check(key.equals(key), "reflexive equals");
        check(copy.hashCode() == key.hashCode(), "equal key copy shares hashCode");
    }

    static class RecKey implements RSAPrivateCrtKey {
        public BigInteger getPrimeP() { return BigInteger.valueOf(61); }
        public BigInteger getPrimeQ() { return BigInteger.valueOf(53); }
        public BigInteger getPrimeExponentP() { return BigInteger.valueOf(53); }
        public BigInteger getPrimeExponentQ() { return BigInteger.valueOf(49); }
        public BigInteger getCrtCoefficient() { return BigInteger.valueOf(38); }
        public BigInteger getPublicExponent() { return BigInteger.valueOf(17); }
        public BigInteger getPrivateExponent() { return BigInteger.valueOf(2753); }
        public BigInteger getModulus() { return BigInteger.valueOf(3233); }
        public String getAlgorithm() { return "RSA-REC"; }
        public String getFormat() { return "PKCS#8-REC"; }
        public byte[] getEncoded() { return new byte[]{6}; }
    }
    static boolean hasInterface(Class<?> c, String name) {
        for (Class<?> i : c.getInterfaces()) if (i.getName().equals(name)) return true;
        return false;
    }
    static void checkInterfaces(Class<?> c, String[] names) {
        for (String n : names) check(hasInterface(c, n), "implements " + n);
    }
    static void checkMethods(Class<?> c, String[] names) {
        for (String n : names) check(hasMethod(c, n), "method " + n);
    }
    static boolean hasMethod(Class<?> c, String name) {
        for (Method m : c.getDeclaredMethods()) if (m.getName().equals(name)) return true;
        return false;
    }
    static void checkEnumConstants(Class<?> c, String[] names) {
        Object[] cs = c.getEnumConstants();
        check(cs != null, "enum constants");
        check(cs.length == names.length, "enum constant count");
        for (String n : names) check(hasConst(cs, n), "constant " + n);
    }
    static boolean hasConst(Object[] cs, String name) {
        for (Object o : cs) if (((Enum<?>) o).name().equals(name)) return true;
        return false;
    }
}
