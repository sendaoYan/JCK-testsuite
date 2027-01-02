/*
 * @test
 * @summary JLS 11.2.3: an instance variable initializer or instance initializer
 *          of a named class may not throw a checked exception class unless the
 *          exception class or one of its superclasses is declared in the throws
 *          clause of every explicitly declared constructor.
 * @compile/fail/ref=InstanceInitializerOneConstructorUndeclared.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InstanceInitializerOneConstructorUndeclared.java
 */

import java.io.IOException;

class InstanceInitializerOneConstructorUndeclared {
    {
        if (System.nanoTime() < 0) throw new IOException();   // error: second constructor does not declare IOException
    }

    InstanceInitializerOneConstructorUndeclared() throws IOException {}

    InstanceInitializerOneConstructorUndeclared(int x) {}
}
