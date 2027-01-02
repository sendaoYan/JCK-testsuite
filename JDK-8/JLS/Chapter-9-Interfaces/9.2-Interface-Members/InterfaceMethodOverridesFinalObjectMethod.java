/*
 * @test
 * @summary JLS 9.2 (Java SE 8): it is a compile-time error for an interface to
 *          explicitly declare a method override-equivalent to a final public
 *          method of Object, such as getClass().
 * @compile/fail/ref=InterfaceMethodOverridesFinalObjectMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceMethodOverridesFinalObjectMethod.java
 */

interface InterfaceMethodOverridesFinalObjectMethod {
    Class<?> getClass();   // error: overridden method is final
}
