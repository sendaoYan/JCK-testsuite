/*
 * @test
 * @summary JLS 15.13.1 (Java SE 8): "It is a compile-time error if a method
 *          reference expression has the form ReferenceType :: Identifier,
 *          and the compile-time declaration is static, and ReferenceType is
 *          not a simple or qualified name (§6.2)."  MrefGeneric<String> is a
 *          parameterized type, not a name.
 * @compile/fail/ref=MethodReferenceStaticOnParameterizedType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodReferenceStaticOnParameterizedType.java
 */

class MrefGeneric<T> {
    static void s() { }
}

class MethodReferenceStaticOnParameterizedType {
    Runnable r = MrefGeneric<String>::s;   // error: static method reference with type arguments
}
