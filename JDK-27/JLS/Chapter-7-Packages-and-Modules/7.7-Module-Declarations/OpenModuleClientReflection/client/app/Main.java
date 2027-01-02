package app;

import java.lang.reflect.Field;
import java.lang.reflect.InaccessibleObjectException;
import p.Exported;

public class Main {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        // openmod exports p at compile time; q is not exported but is opened
        // implicitly because openmod is an open module.
        Exported e = new Exported();
        check(e.pub == 7, "exported package accessible at compile time");

        Class<?> openHidden = Class.forName("q.Hidden");
        Object oh = openHidden.getDeclaredConstructor().newInstance();
        Field ohSecret = openHidden.getDeclaredField("secret");
        ohSecret.setAccessible(true);
        check(ohSecret.getInt(oh) == 7, "open module grants reflective access to non-exported package");

        // normalmod exports r but does not open it: deep reflection is denied.
        Class<?> normHidden = Class.forName("r.Hidden");
        Object nh = normHidden.getDeclaredConstructor().newInstance();
        Field nhSecret = normHidden.getDeclaredField("secret");
        boolean denied = false;
        try {
            nhSecret.setAccessible(true);
        } catch (InaccessibleObjectException expected) {
            denied = true;
        }
        check(denied, "normal module denies deep reflective access");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
