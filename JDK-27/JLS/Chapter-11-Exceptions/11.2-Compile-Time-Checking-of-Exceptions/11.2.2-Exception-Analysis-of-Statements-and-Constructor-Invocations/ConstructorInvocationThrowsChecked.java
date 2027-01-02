/*
 * @test
 * @summary JLS 11.2.2: a constructor invocation can throw an exception class E
 *          that the invoked constructor's throws clause declares, or that an
 *          expression of its argument list can throw.
 * @compile/fail/ref=ConstructorInvocationThrowsChecked.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConstructorInvocationThrowsChecked.java
 */

import java.io.IOException;

class ConstructorInvocationThrowsChecked {
    static class Base {
        Base() throws IOException {}
    }

    static class Sub extends Base {
        Sub() {
            super();   // error: unreported IOException from invoked superclass constructor
        }
    }

    static class ThisCtor {
        ThisCtor() {
            this(1);   // error: unreported IOException from invoked this() constructor
        }

        ThisCtor(int x) throws IOException {}
    }

    static class Base2 {
        Base2(int x) {}
    }

    static class ArgCtor extends Base2 {
        ArgCtor() {
            super(f());   // error: unreported IOException thrown by argument expression
        }

        static int f() throws IOException { return 1; }
    }
}
