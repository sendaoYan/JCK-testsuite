/*
 * @test
 * @summary JLS 15.8.2/6.6: the type named in a class literal must be
 *          accessible; a private nested class of another top-level class
 *          cannot be named, so the class literal is a compile-time error.
 * @compile/fail/ref=ClassLiteralInaccessibleClass.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ClassLiteralInaccessibleClass.java
 */

class ClassWithPrivateNested {
    private static class P { }
}

class ClassLiteralInaccessibleClass {
    Class<?> c = ClassWithPrivateNested.P.class;
}
