/*
 * @test
 * @summary JLS 12.4.1: a class is not initialized under any other circumstance
 *          than the listed active uses: a class literal, Class.forName(name,
 *          false, loader), array creation, a cast, an instanceof test, and
 *          declaring a variable do not initialize it, whereas
 *          Class.forName(name) does.
 * @run main NoInitUnderOtherCircumstances
 */

public class NoInitUnderOtherCircumstances {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Tracker {
        static boolean initialized;
    }

    static class T {
        static {
            Tracker.initialized = true;
        }
    }

    public static void main(String[] args) throws Exception {
        ClassLoader cl = NoInitUnderOtherCircumstances.class.getClassLoader();
        String name = "NoInitUnderOtherCircumstances$T";

        Class<?> literal = T.class;
        check(literal == T.class, "class literal yields the Class object for T");
        check(!Tracker.initialized, "class literal does not initialize T");

        Class<?> loaded = Class.forName(name, false, cl);
        check(loaded == T.class, "Class.forName(name, false, cl) returns T");
        check(!Tracker.initialized, "Class.forName(name, false, cl) does not initialize T");

        T[] arr = new T[3];
        check(arr.length == 3 && arr[0] == null, "array of T created");
        check(!Tracker.initialized, "array creation does not initialize T");

        Object o = new Object();
        boolean cce = false;
        try {
            T t = (T) o;
            throw new AssertionError("cast should have thrown ClassCastException: " + t);
        } catch (ClassCastException expected) {
            cce = true;
        }
        check(cce, "cast to T fails with ClassCastException");
        check(!Tracker.initialized, "cast does not initialize T");

        boolean isT = o instanceof T;
        check(!isT, "instanceof T is false");
        check(!Tracker.initialized, "instanceof does not initialize T");

        T variable = null;
        check(variable == null, "variable of type T declared");
        check(!Tracker.initialized, "declaring a variable does not initialize T");

        Class.forName(name);
        check(Tracker.initialized, "Class.forName(name) initializes T");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
