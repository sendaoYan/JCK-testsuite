/*
 * @test
 * @summary java.util.concurrent.atomic.AtomicReference conformance: white-box structure plus
 *          black-box behavior of get/set/lazySet/getAndSet/compareAndSet/weakCompareAndSet,
 *          update/accumulate, toString, ordering accessors, compareAndExchange, and a
 *          concurrent updateAndGet.
 * @run main AtomicReferenceTest
 */

import java.io.Serializable;
import java.util.concurrent.atomic.AtomicReference;

public class AtomicReferenceTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static void await(java.util.concurrent.CountDownLatch latch) {
        try { latch.await(); } catch (InterruptedException e) { throw new RuntimeException(e); }
    }

    // ---- Part 1: white-box (structural) ----
    static void testWhiteBox() throws Exception {
        Class<?> c = Class.forName("java.util.concurrent.atomic.AtomicReference");
        check(!c.isInterface(), "AtomicReference is a class, not an interface");
        check(!java.lang.reflect.Modifier.isAbstract(c.getModifiers()), "AtomicReference is concrete");
        check(c.getSuperclass() == Object.class, "AtomicReference extends Object");
        check(Serializable.class.isAssignableFrom(c), "AtomicReference implements Serializable");
        c.getConstructor();
        c.getConstructor(Object.class);
        c.getMethod("get");
        c.getMethod("compareAndSet", Object.class, Object.class);
        c.getMethod("updateAndGet", java.util.function.UnaryOperator.class);
        passed++;
    }

    // ---- Part 2: black-box (behavioral) ----
    static void testBlackBox() throws Exception {
        testScalar();
        testUpdateAccessors();
        testConcurrent();
    }

    static void testScalar() {
        AtomicReference<String> r = new AtomicReference<>();
        check(r.get() == null, "default constructor initial null");
        check("x".equals(new AtomicReference<>("x").get()), "constructor(value)");

        r.set("a");
        check("a".equals(r.get()), "set/get");
        check("a".equals(r.getAndSet("b")) && "b".equals(r.get()), "getAndSet returns old, sets new");
        check("b".equals(r.toString()), "toString reflects value (String.valueOf)");
        check("null".equals(new AtomicReference<>().toString()), "toString of null value is \"null\"");

        r.lazySet("c");
        check("c".equals(r.get()), "lazySet then get");

        check(r.compareAndSet("c", "d") && "d".equals(r.get()), "compareAndSet success");
        check(!r.compareAndSet("c", "e") && "d".equals(r.get()), "compareAndSet failure returns false, unchanged");

        check(!r.weakCompareAndSet("c", "e") && "d".equals(r.get()), "weakCompareAndSet failure returns false");
        int spins = 0;
        while (!r.weakCompareAndSet("d", "e") && spins < 100_000) spins++;
        check("e".equals(r.get()), "weakCompareAndSet eventually succeeds uncontended");
        int tries = 0;
        while (!r.weakCompareAndSetPlain("e", "f") && ++tries < 1000) {}
        check(tries < 1000 && "f".equals(r.get()), "weakCompareAndSetPlain eventually succeeds");
        r.set("x");
        tries = 0;
        while (!r.weakCompareAndSetVolatile("x", "y") && ++tries < 1000) {}
        check(tries < 1000 && "y".equals(r.get()), "weakCompareAndSetVolatile eventually succeeds");
        r.set("x");
        tries = 0;
        while (!r.weakCompareAndSetAcquire("x", "z") && ++tries < 1000) {}
        check(tries < 1000 && "z".equals(r.get()), "weakCompareAndSetAcquire eventually succeeds");
        r.set("x");
        tries = 0;
        while (!r.weakCompareAndSetRelease("x", "w") && ++tries < 1000) {}
        check(tries < 1000 && "w".equals(r.get()), "weakCompareAndSetRelease eventually succeeds");
    }

    static void testUpdateAccessors() {
        AtomicReference<String> r = new AtomicReference<>("a");
        check("a".equals(r.getAndUpdate(s -> s + "1")) && "a1".equals(r.get()), "getAndUpdate returns old");
        check("a11".equals(r.updateAndGet(s -> s + "1")), "updateAndGet returns new");
        check("a11".equals(r.getAndAccumulate("x", (s, t) -> s + t)) && "a11x".equals(r.get()), "getAndAccumulate returns old");
        check("a11xy".equals(r.accumulateAndGet("y", (s, t) -> s + t)), "accumulateAndGet returns new");

        r.setPlain("p");
        check("p".equals(r.getPlain()), "setPlain/getPlain");
        r.setOpaque("o");
        check("o".equals(r.getOpaque()), "setOpaque/getOpaque");
        r.setRelease("r");
        check("r".equals(r.getAcquire()), "setRelease/getAcquire");

        r.set("v");
        check("v".equals(r.compareAndExchange("v", "w")) && "w".equals(r.get()), "compareAndExchange success returns old");
        check("w".equals(r.compareAndExchange("v", "q")) && "w".equals(r.get()), "compareAndExchange failure returns actual");
    }

    static void testConcurrent() throws Exception {
        final int N = 8, M = 100_000;
        final AtomicReference<Integer> r = new AtomicReference<>(0);
        final java.util.concurrent.CountDownLatch start = new java.util.concurrent.CountDownLatch(1);
        Thread[] ts = new Thread[N];
        for (int i = 0; i < N; i++) {
            ts[i] = new Thread(() -> {
                await(start);
                for (int j = 0; j < M; j++) r.updateAndGet(x -> x + 1);
            });
            ts[i].start();
        }
        start.countDown();
        for (Thread t : ts) t.join();
        check(r.get() == N * M, "concurrent updateAndGet loses no updates");
    }

    // ---- 契约深化：identity 语义 / 函数收到旧引用 / 序列化 identity / @Deprecated ----
    static void testIdentitySemantics() {
        // CAS 按 ==（引用同一性）匹配：两个 equals() 相等的不同对象 CAS 失败
        String a1 = new String("a");
        String a2 = new String("a");
        check(a1.equals(a2) && a1 != a2, "precondition: equals but not same reference");
        AtomicReference<String> r = new AtomicReference<>(a1);
        check(!r.compareAndSet(a2, "b"), "CAS with equals-but-not-same expected fails");
        check(r.get() == a1, "failed identity CAS leaves same reference in place");
        check(r.compareAndExchange(a2, "x") == a1 && r.get() == a1,
                "compareAndExchange failure returns actual (identity) reference");
        check(r.getAndSet(a2) == a1, "getAndSet returns exact old reference");
        // null 期望值参与 identity 匹配
        AtomicReference<String> n = new AtomicReference<>(null);
        check(n.compareAndSet(null, "x"), "CAS(null, x) on null initial succeeds");
        check(!n.compareAndSet(null, "y"), "CAS(null, y) after set fails");
        n.set(null);
        check(!n.compareAndSet("x", "y") && n.get() == null, "CAS with non-null expect on null value fails");
    }

    static void testFunctionReceivesOldReference() {
        AtomicReference<String> r = new AtomicReference<>("a");
        java.util.List<String> seen = new java.util.ArrayList<>();
        String old = r.getAndUpdate(s -> { seen.add(s); return s + "1"; });
        check(seen.size() == 1 && "a".equals(seen.get(0)), "getAndUpdate function receives old value");
        check("a".equals(old), "getAndUpdate returns old reference");
        java.util.List<String> accArgs = new java.util.ArrayList<>();
        r.accumulateAndGet("x", (s, t) -> { accArgs.add(s); accArgs.add(t); return s + t; });
        check("a1".equals(accArgs.get(0)) && "x".equals(accArgs.get(1)),
                "accumulateAndGet combiner receives (old reference, x)");
    }

    static void testSerialization() throws Exception {
        AtomicReference<String> s = new AtomicReference<>("keep");
        java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        try (java.io.ObjectOutputStream oos = new java.io.ObjectOutputStream(bos)) {
            oos.writeObject(s);
        }
        AtomicReference<String> copy;
        try (java.io.ObjectInputStream ois =
                new java.io.ObjectInputStream(new java.io.ByteArrayInputStream(bos.toByteArray()))) {
            @SuppressWarnings("unchecked")
            AtomicReference<String> t = (AtomicReference<String>) ois.readObject();
            copy = t;
        }
        check("keep".equals(copy.get()), "serialization round-trip preserves reference value");
        // 反序列化会重建 String 对象：驻留字面量与流中读出的对象 == 不匹配 → identity CAS 失败
        check(!copy.compareAndSet("keep", "nope"), "identity CAS with interned literal fails on deserialized value");
        check(copy.compareAndSet(copy.get(), "kept"), "CAS with actual stored reference succeeds after round-trip");
        check("kept".equals(copy.get()), "deserialized instance remains operational");
    }

    static void testDeprecationContract() throws Exception {
        java.lang.reflect.Method w = AtomicReference.class.getMethod("weakCompareAndSet", Object.class, Object.class);
        check(w.isAnnotationPresent(Deprecated.class), "weakCompareAndSet is deprecated since JDK-9");
    }

    public static void main(String[] args) throws Exception {
        testWhiteBox();
        testBlackBox();
        testIdentitySemantics();
        testFunctionReceivesOldReference();
        testSerialization();
        testDeprecationContract();
        System.out.println("PASS (" + passed + " assertions)");
    }
}
