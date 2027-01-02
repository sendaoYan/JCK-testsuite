/*
 * @test
 * @summary JLS 9.6.4.4: Override on a static method is a compile-time error
 *          because a static method does not override a method from a supertype.
 * @compile/fail/ref=OverrideOnStaticMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US OverrideOnStaticMethod.java
 */

class OverrideOnStaticMethod {
    @Override
    static void m() {}
}
