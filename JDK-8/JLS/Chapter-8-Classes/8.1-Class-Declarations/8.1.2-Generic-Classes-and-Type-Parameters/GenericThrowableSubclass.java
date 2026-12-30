/*
 * @test
 * @summary JLS 8.1.2 (Java SE 8): it is a compile-time error if a generic class is a direct
 *          or indirect subclass of Throwable.
 * @compile/fail/ref=GenericThrowableSubclass.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US GenericThrowableSubclass.java
 */

class GenericThrowableSubclass<T> extends Throwable {}   // error: generic class may not extend Throwable
