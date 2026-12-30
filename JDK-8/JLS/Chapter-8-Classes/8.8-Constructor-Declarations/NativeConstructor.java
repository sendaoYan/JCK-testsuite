/*
 * @test
 * @summary JLS 8.8.3 (Java SE 8): a constructor cannot be native.
 * @compile/fail/ref=NativeConstructor.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NativeConstructor.java
 */

class NativeConstructor {
    native NativeConstructor();   // error: modifier native not allowed here
}
