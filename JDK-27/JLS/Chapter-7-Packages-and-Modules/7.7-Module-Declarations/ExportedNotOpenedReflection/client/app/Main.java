package app;

import java.lang.reflect.Field;
import java.lang.reflect.InaccessibleObjectException;
import x.Api;

public class Main {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        // x is exported: compile-time reference and public member access.
        Api api = new Api();
        check(api.pub == 1, "compile-time access to exported type");
        Field pub = Api.class.getField("pub");
        check(pub.getInt(api) == 1, "reflective access to public member of exported package");

        // q is opened: constructor and private field are reflectively accessible.
        Class<?> opened = Class.forName("q.Opened");
        Object instance = opened.getDeclaredConstructor().newInstance();
        Field secret = opened.getDeclaredField("secret");
        secret.setAccessible(true);
        check(secret.getInt(instance) == 42, "private member of opened package accessible");

        // x is exported but not opened: deep reflection on private member fails.
        Field apiSecret = Api.class.getDeclaredField("secret");
        boolean denied = false;
        try {
            apiSecret.setAccessible(true);
        } catch (InaccessibleObjectException expected) {
            denied = true;
        }
        check(denied, "private member of exported-only package denied");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
