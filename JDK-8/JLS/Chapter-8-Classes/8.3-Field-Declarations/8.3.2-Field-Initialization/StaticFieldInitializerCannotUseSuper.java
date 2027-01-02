/*
 * @test
 * @summary JLS 8.3.2 (Java SE 8): it is a compile-time error if the keyword super
 *          occurs in a class variable initializer.
 * @compile/fail/ref=StaticFieldInitializerCannotUseSuper.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticFieldInitializerCannotUseSuper.java
 */
class StaticFieldInitializerCannotUseSuper {
    int y;
    static int z = super.hashCode();   // error: non-static variable super cannot be referenced from a static context
}
