/*
 * @test
 * @summary JLS 8.10.2: it is a compile-time error for the body of a record
 *          declaration to contain a method declaration that is native.
 * @compile/fail/ref=RecordNativeMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordNativeMethod.java
 */
record RecordNativeMethod(int x) {
    native void m();   // error: modifier native not allowed here
}
