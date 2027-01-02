/*
 * @test
 * @summary JLS 8.4.8.4: it is a compile-time error if a class inherits a default
 *          method whose signature is override-equivalent with another method
 *          inherited by the class (here two default methods from interfaces).
 * @compile/fail/ref=InheritConflictingDefaultMethods.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InheritConflictingDefaultMethods.java
 */
interface DefaultI {
    default void m() {}
}

interface DefaultJ {
    default void m() {}
}

class InheritConflictingDefaultMethods implements DefaultI, DefaultJ {
    // error: types DefaultI and DefaultJ are incompatible; inherits unrelated defaults for m()
}
