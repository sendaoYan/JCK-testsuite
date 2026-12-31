/*
 * @test
 * @summary java.util.prefs.PreferencesFactory conformance: white-box structure + black-box behavior.
 * @run main/othervm PreferencesFactoryTest
 */

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;
import java.util.prefs.AbstractPreferences;
import java.util.prefs.Preferences;
import java.util.prefs.PreferencesFactory;
import java.util.stream.Stream;

public class PreferencesFactoryTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // ---- Part 1: white-box (structural) ----
    static void testWhiteBox() throws Exception {
        Class<?> c = Class.forName("java.util.prefs.PreferencesFactory");
        check(c.isInterface(), "interface");
        check(Modifier.isPublic(c.getModifiers()), "public");
        check(c.getInterfaces().length == 0, "no superinterfaces");

        Method user = c.getMethod("userRoot");
        Method sys = c.getMethod("systemRoot");
        check(Modifier.isAbstract(user.getModifiers()), "userRoot abstract");
        check(Modifier.isAbstract(sys.getModifiers()), "systemRoot abstract");
        check(user.getReturnType() == Preferences.class, "userRoot returns Preferences");
        check(sys.getReturnType() == Preferences.class, "systemRoot returns Preferences");
    }

    // in-memory Preferences node, so the factory never touches real prefs
    static class Mem extends AbstractPreferences {
        final Map<String, String> store = new TreeMap<>();
        final Map<String, Mem> children = new TreeMap<>();
        final boolean user;
        Mem(AbstractPreferences parent, String name, boolean user) { super(parent, name); this.user = user; }
        @Override public boolean isUserNode() { return user; }
        @Override protected String getSpi(String key) { return store.get(key); }
        @Override protected void putSpi(String key, String value) { store.put(key, value); }
        @Override protected void removeSpi(String key) { store.remove(key); }
        @Override protected String[] keysSpi() { return store.keySet().toArray(new String[0]); }
        @Override protected String[] childrenNamesSpi() { return children.keySet().toArray(new String[0]); }
        @Override protected AbstractPreferences childSpi(String name) {
            Mem c = children.get(name);
            if (c == null) { c = new Mem(this, name, user); children.put(name, c); }
            return c;
        }
        @Override protected void removeNodeSpi() {
            AbstractPreferences p = (AbstractPreferences) parent();
            if (p instanceof Mem) ((Mem) p).children.remove(name());
        }
        @Override protected void flushSpi() {}
        @Override protected void syncSpi() {}
    }

    // ---- Part 2: black-box (behavioral) ----
    static void testBlackBox() throws Exception {
        final Preferences injectedUser = new Mem(null, "", true);
        final Preferences injectedSystem = new Mem(null, "", false);

        PreferencesFactory factory = new PreferencesFactory() {
            public Preferences systemRoot() { return injectedSystem; }
            public Preferences userRoot() { return injectedUser; }
        };

        // the factory returns exactly the injected instances
        check(factory.userRoot() == injectedUser, "userRoot returns injected instance");
        check(factory.systemRoot() == injectedSystem, "systemRoot returns injected instance");
        check(factory.userRoot().isUserNode(), "userRoot isUserNode");
        check(!factory.systemRoot().isUserNode(), "systemRoot not isUserNode");
        check(factory.userRoot() != factory.systemRoot(), "distinct trees");

        // the returned nodes are real, usable Preferences
        Preferences node = factory.userRoot().node("app");
        node.put("k", "v");
        check("v".equals(node.get("k", null)), "put/get on factory userRoot");
        check(node.parent() == injectedUser, "node parent is factory root");
    }


    // ===================== 契约深化：userRoot/systemRoot 契约（默认工厂单例根） =====================
    static void testContracts() throws Exception {
        java.util.prefs.PreferencesFactory f =
                new java.util.prefs.PreferencesFactory() {
                    public java.util.prefs.Preferences userRoot() { return java.util.prefs.Preferences.userRoot(); }
                    public java.util.prefs.Preferences systemRoot() { return java.util.prefs.Preferences.systemRoot(); }
                };
        java.util.prefs.Preferences ur = f.userRoot();
        java.util.prefs.Preferences sr = f.systemRoot();
        check(ur != null && sr != null, "factory roots non-null");
        check(ur != sr, "userRoot distinct from systemRoot");
        check(ur == java.util.prefs.Preferences.userRoot(), "userRoot stable across calls");
        check(sr == java.util.prefs.Preferences.systemRoot(), "systemRoot stable across calls");
        check("/".equals(ur.absolutePath()) && "/".equals(sr.absolutePath()), "roots have absolute path /");
        // 与 user 节点交互不抛
        java.util.prefs.Preferences n = ur.node("/jck/testFactory1");
        try {
            n.put("k", "v");
            check("v".equals(n.get("k", "d")), "factory userRoot usable");
            n.clear();
        } finally {
            try { n.removeNode(); } catch (Exception ignore) { }
        }
    }

    public static void main(String[] args) throws Exception {
        // Redirect the preferences roots to an isolated temp directory before any
        // Preferences.userRoot()/systemRoot() call, so the default file-backed factory
        // never writes ~/.java/.userPrefs; restore the properties and remove the
        // directory afterwards.
        Path prefsRoot = Files.createTempDirectory("jck-prefs-");
        String userProp = "java.util.prefs.userRoot";
        String sysProp = "java.util.prefs.systemRoot";
        String oldUser = System.getProperty(userProp);
        String oldSys = System.getProperty(sysProp);
        try {
            System.setProperty(userProp, prefsRoot.resolve("user").toString());
            System.setProperty(sysProp, prefsRoot.resolve("sys").toString());
            // FileSystemPreferences appends ".java/.userPrefs" to userRoot and
            // ".systemPrefs" to systemRoot. Pre-create both backing dirs: if the
            // system dir is missing, FileSystemPreferences silently falls back to
            // ${java.home}/.systemPrefs and writes into the JDK install tree.
            Files.createDirectories(prefsRoot.resolve("user/.java/.userPrefs"));
            Files.createDirectories(prefsRoot.resolve("sys/.systemPrefs"));
            try { testContracts(); } catch (Exception e) { throw new RuntimeException(e); }
            testWhiteBox();
            testBlackBox();
            System.out.println("PASS (" + passed + " assertions)");
        } finally {
            restore(userProp, oldUser);
            restore(sysProp, oldSys);
            deleteRecursively(prefsRoot);
        }
    }

    static void restore(String key, String old) {
        if (old == null) System.clearProperty(key);
        else System.setProperty(key, old);
    }

    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (Stream<Path> s = Files.walk(p)) {
            s.sorted(Comparator.reverseOrder())
             .forEach(x -> { try { Files.deleteIfExists(x); } catch (Exception ignore) { } });
        } catch (Exception ignore) { }
    }
}
