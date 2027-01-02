/*
 * @test
 * @summary JLS 9.4.1.3 (Java SE 8): a class that implements two interfaces with
 *          override-equivalent default methods inherits a conflict that must be
 *          resolved by an overriding declaration.
 * @compile/fail/ref=DefaultMethodClassDiamondConflict.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DefaultMethodClassDiamondConflict.java
 */

interface A { default void m() {} }
interface B { default void m() {} }

class DefaultMethodClassDiamondConflict implements A, B {   // error: types A and B are incompatible
}
