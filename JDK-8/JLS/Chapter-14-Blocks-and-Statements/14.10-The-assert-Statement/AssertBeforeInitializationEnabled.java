/*
 * @test
 * @summary JLS 14.10 (Java SE 8): an assert statement that is executed before
 *          its class has completed initialization is enabled, even when the
 *          top-level class does not enable assertions (Foo/Bar/Baz example:
 *          prints "Asserts enabled" then "Asserts disabled" without -ea).
 * @run main/othervm AssertBeforeInitializationEnabled
 */

import java.util.ArrayList;
import java.util.List;

public class AssertBeforeInitializationEnabled {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }
    static final List<Boolean> results = new ArrayList<>();

    public static void main(String[] args) {
        // Triggers initialization of Baz; before Baz finishes initializing,
        // Bar's static initializer calls Baz.testAsserts(); the call from main
        // then executes after Baz has completed initialization.
        Baz.testAsserts();

        check(results.size() == 2, "two invocations recorded");
        check(Boolean.TRUE.equals(results.get(0)),
                "assert before class initialization completes is enabled");
        check(Boolean.FALSE.equals(results.get(1)),
                "assert after initialization is disabled without -ea");
        System.out.println("PASS (" + passed + " assertions)");
    }
}

class Bar {
    static {
        Baz.testAsserts();   // executes before Baz is initialized
    }
}

class Baz extends Bar {
    static void testAsserts() {
        boolean enabled = false;
        assert enabled = true;
        AssertBeforeInitializationEnabled.results.add(enabled);
    }
}
