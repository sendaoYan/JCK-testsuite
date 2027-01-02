/*
 * @test
 * @summary JLS 8.4.3: it is a compile-time error if a method declaration that
 *          contains the keyword abstract also contains the keyword native.
 * @compile/fail/ref=AbstractNativeMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AbstractNativeMethod.java
 */
abstract class AbstractNativeMethod {
    abstract native void m();   // error: illegal combination of modifiers
}
