/*
 * @test
 * @summary JLS 8.4.5: void is return-type-substitutable only for void; an
 *          overriding method cannot change a void return type to a value type
 *          or a value type to void.
 * @compile/fail/ref=VoidNonVoidReturnTypeOverride.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US VoidNonVoidReturnTypeOverride.java
 */

class VoidBase {
    void m() {}
}

class IntSub extends VoidBase {
    int m() { return 1; }   // error: incompatible return type
}

class IntBase {
    int m() { return 1; }
}

class VoidSub extends IntBase {
    void m() {}   // error: incompatible return type
}
