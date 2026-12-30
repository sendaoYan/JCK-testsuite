/*
 * @test
 * @summary JLS 11.1.1 (Java SE 8): a subclass of Throwable must not be generic.
 * @compile/fail/ref=ThrowableCannotBeGeneric.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ThrowableCannotBeGeneric.java
 */

class ThrowableCannotBeGeneric<E> extends Throwable {   // error: generic class may not extend java.lang.Throwable
}
