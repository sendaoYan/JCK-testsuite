/*
 * @test
 * @summary JLS 11.2.2: a constructor invocation can throw an exception class E
 *          declared by the invoked constructor's throws clause; a constructor
 *          that declares E is legal for super(...), this(...) and for an
 *          argument expression that throws E.
 * @compile ConstructorInvocationDeclaredThrows.java
 */

import java.io.IOException;

class ConstructorInvocationDeclaredThrows {
    static class Base {
        Base() throws IOException {}
    }

    static class Sub extends Base {
        Sub() throws IOException {
            super();
        }
    }

    static class ThisCtor {
        ThisCtor() throws IOException {
            this(1);
        }

        ThisCtor(int x) throws IOException {}
    }

    static class Base2 {
        Base2(int x) {}
    }

    static class ArgCtor extends Base2 {
        ArgCtor() throws IOException {
            super(f());
        }

        static int f() throws IOException { return 1; }
    }
}
