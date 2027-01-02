/*
 * @test
 * @summary JLS 15.13.1: a ClassType::new method reference requires an
 *          accessible constructor; a private constructor in another class is
 *          a compile-time error.
 * @compile/fail/ref=ConstructorReferenceInaccessible.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConstructorReferenceInaccessible.java
 */

import java.util.function.Supplier;

class PrivateCtor {
    private PrivateCtor() { }
}

class ConstructorReferenceInaccessible {
    Supplier<PrivateCtor> s = PrivateCtor::new;
}
