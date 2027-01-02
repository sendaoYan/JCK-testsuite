/*
 * @test
 * @summary JLS 8.4.8.4: the exception for an abstract method declared in a
 *          superclass does not apply when all override-equivalent abstract
 *          methods are declared in interfaces; a class inheriting a default and
 *          an abstract method from interfaces is a compile-time error unless it
 *          overrides the method.
 * @compile/fail/ref=InheritDefaultAndAbstractFromInterfaces.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InheritDefaultAndAbstractFromInterfaces.java
 */
interface MixDefaultI {
    default void m() {}
}

interface MixAbstractJ {
    void m();
}

class InheritDefaultAndAbstractFromInterfaces implements MixDefaultI, MixAbstractJ {
    // error: does not override abstract method m() in MixAbstractJ
}
