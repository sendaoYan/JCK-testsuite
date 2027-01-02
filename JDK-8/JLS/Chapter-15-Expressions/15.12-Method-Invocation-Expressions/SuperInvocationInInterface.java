/*
 * @test
 * @summary JLS 15.12.1 (Java SE 8): for a method invocation of the form
 *          super.m(), "It is a compile-time error if T is the class Object or
 *          T is an interface."  A default method cannot qualify super.
 * @compile/fail/ref=SuperInvocationInInterface.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SuperInvocationInInterface.java
 */

interface SuperInvocationInInterface {
    default String m() {
        return super.toString();   // error: super cannot be referenced in an interface
    }
}
