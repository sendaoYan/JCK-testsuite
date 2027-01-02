/*
 * @test
 * @summary JLS 9.1.2 (Java SE 8): it is a compile-time error to refer to a type
 *          parameter of an interface in a member type declaration of that
 *          interface (member types of interfaces are implicitly static).
 * @compile/fail/ref=InterfaceNestedClassCannotUseTypeParameter.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceNestedClassCannotUseTypeParameter.java
 */

interface InterfaceNestedClassCannotUseTypeParameter<T> {
    class C {
        T t;   // error: non-static type variable T cannot be referenced from a static context
    }
}
