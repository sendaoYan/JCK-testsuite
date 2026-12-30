/*
 * @test
 * @summary JLS 8.4.8.1 (Java SE 8): an instance method cannot override a static method.
 * @compile/fail/ref=CannotOverrideStaticMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CannotOverrideStaticMethod.java
 */

class Super {
    static void m() {}
}

class CannotOverrideStaticMethod extends Super {
    void m() {}   // error: cannot override static method
}
