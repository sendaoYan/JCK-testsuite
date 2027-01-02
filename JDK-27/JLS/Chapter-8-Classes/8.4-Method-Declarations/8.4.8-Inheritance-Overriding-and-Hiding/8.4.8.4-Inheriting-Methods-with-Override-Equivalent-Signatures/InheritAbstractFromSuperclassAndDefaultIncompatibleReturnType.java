/*
 * @test
 * @summary JLS 8.4.8.4: when a class inherits an abstract method from a
 *          superclass and an override-equivalent default method from an
 *          interface, one inherited method must be return-type-substitutable for
 *          the other; otherwise a compile-time error occurs.
 * @compile/fail/ref=InheritAbstractFromSuperclassAndDefaultIncompatibleReturnType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InheritAbstractFromSuperclassAndDefaultIncompatibleReturnType.java
 */
abstract class IncompatibleBase {
    abstract Number m();
}

interface IncompatibleDefault {
    default String m() { return "x"; }
}

abstract class InheritAbstractFromSuperclassAndDefaultIncompatibleReturnType
        extends IncompatibleBase implements IncompatibleDefault {
    // error: String is not return-type-substitutable for Number
}
