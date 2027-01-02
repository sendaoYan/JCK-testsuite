/*
 * @test
 * @summary JLS 11.2.3: an instance initializer of an anonymous class can throw
 *          a checked exception only if the enclosing method (via the generated
 *          constructor's throws clause) declares it.
 * @compile/fail/ref=AnonymousClassInitializerUnreported.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnonymousClassInitializerUnreported.java
 */

import java.io.IOException;

class AnonymousClassInitializerUnreported {
    static Runnable make() {
        return new Runnable() {
            {
                if (System.nanoTime() < 0) throw new IOException("from initializer");
            }
            public void run() {}
        };
    }
}
