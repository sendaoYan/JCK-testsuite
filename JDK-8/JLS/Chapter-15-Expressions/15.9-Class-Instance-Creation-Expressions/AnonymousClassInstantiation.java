/*
 * @test
 * @summary JLS 15.9.1 (Java SE 8): an anonymous class creation may extend a
 *          non-final class or implement an interface; TypeArguments before
 *          the class body denote a well-formed parameterized type; a
 *          qualified class instance creation declares an anonymous subclass
 *          of an inner member class of the Primary's type.
 * @run main AnonymousClassInstantiation
 */

import java.util.ArrayList;
import java.util.List;

public class AnonymousClassInstantiation {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Outer {
        class Inner {
            String who() { return "Inner"; }
        }
    }

    public static void main(String[] args) {
        Object o = new Object() {
            public String toString() { return "anon"; }
        };
        check("anon".equals(o.toString()), "anonymous subclass of Object");
        check(o.getClass() != Object.class, "anonymous class is a new subclass");

        List<String> l = new ArrayList<String>() { };
        l.add("x");
        check("x".equals(l.get(0)), "anonymous subclass of parameterized ArrayList<String>");

        Runnable r = new Runnable() {
            public void run() { }
        };
        check(r instanceof Runnable, "anonymous implementation of an interface");

        Outer outer = new Outer();
        Outer.Inner inner = outer.new Inner() { };
        check("Inner".equals(inner.who()), "qualified anonymous subclass of an inner class");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
