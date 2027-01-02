/*
 * @test
 * @summary JLS 15.9.1 with 15.9.2 (Java SE 8): an unqualified class instance
 *          creation of an inner member class requires an enclosing instance;
 *          when the class instance creation expression occurs in a static
 *          context (here a top-level class's instance initializer, which is
 *          not enclosed by AnonymousOuter) a compile-time error occurs.
 * @compile/fail/ref=AnonymousNonStaticInnerNoEnclosingInstance.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnonymousNonStaticInnerNoEnclosingInstance.java
 */

class AnonymousOuter {
    class Inner { }
}

class AnonymousNonStaticInnerNoEnclosingInstance {
    Object o = new AnonymousOuter.Inner() { };   // error: an enclosing instance that contains AnonymousOuter.Inner is required
}
