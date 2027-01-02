/*
 * @test
 * @summary JLS 15.8.2 (Java SE 8): "It is a compile-time error if the named
 *          type does not denote a type that is accessible (§6.6) and in scope
 *          (§6.3) at the point where the class literal appears."
 * @compile/fail/ref=ClassLiteralInaccessibleType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ClassLiteralInaccessibleType.java
 */

class ClassLiteralHolder {
    private static class Hidden { }
}

class ClassLiteralInaccessibleType {
    Class<?> c = ClassLiteralHolder.Hidden.class;   // error: Hidden has private access in ClassLiteralHolder
}
