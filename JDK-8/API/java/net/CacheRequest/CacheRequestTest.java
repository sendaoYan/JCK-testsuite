/*
 * @test
 * @summary java.net.CacheRequest conformance: white-box structure + black-box behavior.
 * @run main CacheRequestTest
 */

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.CacheRequest;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.HashSet;
import java.util.Set;

public class CacheRequestTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); passed++; }

    // ===== original assertions preserved verbatim =====
    static void testLegacy() throws Exception {
        Class<?> c = Class.forName("java.net.CacheRequest");
        check(java.lang.reflect.Modifier.isAbstract(c.getModifiers()), "is abstract");
        check(!c.isInterface(), "not interface");
        check("java.lang.Object".equals(c.getSuperclass().getName()), "superclass");
        java.util.Set<String> names = new java.util.HashSet<String>();
        for (java.lang.reflect.Method m : c.getMethods()) names.add(m.getName());
        check(names.contains("abort"), "has method abort");
        check(names.contains("getBody"), "has method getBody");
    }

    static void testWhiteBox() throws Exception {
        Class<?> c = Class.forName("java.net.CacheRequest");
        check(Modifier.isPublic(c.getModifiers()), "public");
        check(Modifier.isAbstract(c.getModifiers()), "abstract");
        check(Modifier.isPublic(c.getConstructor().getModifiers()), "public no-arg ctor");
        check(c.getMethod("getBody") != null, "getBody");
        check(c.getMethod("abort") != null, "abort");
        check(Modifier.isAbstract(c.getMethod("getBody").getModifiers()), "getBody abstract");
        check(Modifier.isAbstract(c.getMethod("abort").getModifiers()), "abort abstract");
        check(c.getMethod("getBody").getReturnType() == java.io.OutputStream.class, "getBody -> OutputStream");
        check(c.getMethod("abort").getReturnType() == void.class, "abort -> void");
        check(c.getMethod("getBody").getExceptionTypes().length == 1
            && c.getMethod("getBody").getExceptionTypes()[0] == java.io.IOException.class,
            "getBody declares IOException");
        check(c.getMethod("abort").getExceptionTypes().length == 0, "abort declares no checked exceptions");
        Set<String> names = new HashSet<String>();
        for (Method m : c.getMethods())
            if (m.getDeclaringClass() != Object.class) names.add(m.getName());
        check(names.size() == 2, "exactly 2 declared public methods");
        try {
            c.getDeclaredConstructor().newInstance();
            check(false, "newInstance should fail");
        } catch (InstantiationException e) {
            check(true, "InstantiationException");
        } catch (InvocationTargetException e) {
            check(true, "wrapped InstantiationException");
        }
    }

    static void testBlackBox() throws Exception {
        final ByteArrayOutputStream body = new ByteArrayOutputStream();
        final boolean[] aborted = { false };
        final int[] abortCount = { 0 };
        CacheRequest req = new CacheRequest() {
            public OutputStream getBody() { return body; }
            public void abort() { aborted[0] = true; abortCount[0]++; }
        };
        OutputStream os = req.getBody();
        os.write("cached".getBytes("UTF-8"));
        check(new String(body.toByteArray(), "UTF-8").equals("cached"), "body written");
        check(!aborted[0], "not aborted yet");
        req.abort();
        check(aborted[0], "aborted");
        // abort has no state machine in the base class: subclass decides idempotency
        req.abort();
        check(abortCount[0] == 2, "abort called twice reaches subclass twice");
        // getBody may return the same stream reference (subclass-defined)
        OutputStream os2 = req.getBody();
        check(os2 == body, "getBody stable reference here");
        os2.write('x');
        check(body.size() == 7, "second stream still backed by same buffer");
    }

    // ===== deepened contract tests (batch D) =====

    static void testStreamSemantics() throws Exception {
        final int[] calls = { 0 };
        CacheRequest fresh = new CacheRequest() {
            public OutputStream getBody() {
                calls[0]++;
                return new ByteArrayOutputStream();
            }
            public void abort() { }
        };
        OutputStream a = fresh.getBody();
        OutputStream b = fresh.getBody();
        check(a != b, "getBody may return independent streams");
        check(calls[0] == 2, "getBody invoked per call");
        a.write(1);
        b.write(2);
        // abort does not interact with getBody in the base contract
        fresh.abort();
        OutputStream c = fresh.getBody();
        check(c != null, "getBody usable after abort (subclass allows)");
        // throwing subclass
        CacheRequest failing = new CacheRequest() {
            public OutputStream getBody() throws IOException { throw new IOException("no-stream"); }
            public void abort() { }
        };
        try { failing.getBody(); check(false, "getBody IOException should propagate"); }
        catch (IOException e) { check(e.getMessage().equals("no-stream"), "getBody IOException propagated"); }
    }

    static void testObjectContracts() throws Exception {
        final ByteArrayOutputStream body = new ByteArrayOutputStream();
        CacheRequest r1 = new CacheRequest() {
            public OutputStream getBody() { return body; }
            public void abort() { }
        };
        CacheRequest r2 = new CacheRequest() {
            public OutputStream getBody() { return body; }
            public void abort() { }
        };
        check(r1.equals(r1), "identity equals inherited from Object");
        check(!r1.equals(r2), "two instances are not equal (Object identity)");
        check(r1.hashCode() == System.identityHashCode(r1), "hashCode is identity hashCode");
        check(r1.toString() != null && !r1.toString().isEmpty(), "toString non-empty");
        // anonymous subclasses can capture state and expose it via getBody ordering
        final boolean[] abortBeforeBody = { false };
        CacheRequest stateful = new CacheRequest() {
            boolean aborted;
            public OutputStream getBody() {
                abortBeforeBody[0] = aborted;
                return new ByteArrayOutputStream();
            }
            public void abort() { aborted = true; }
        };
        stateful.getBody();
        check(!abortBeforeBody[0], "body requested before abort sees not-aborted");
        stateful.abort();
        stateful.getBody();
        check(abortBeforeBody[0], "body requested after abort sees aborted");
    }

    public static void main(String[] args) throws Exception {
        testLegacy();
        testWhiteBox();
        testBlackBox();
        testStreamSemantics();
        testObjectContracts();
        System.out.println("PASS (" + passed + " assertions)");
    }
}
