/*
 * @test
 * @summary JLS 15.12.1 (Java SE 8): for a class-qualified super invocation
 *          C.super.m(), "It is a compile-time error if C is ... the class
 *          Object."
 * @compile/fail/ref=SuperInvocationOnObject.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SuperInvocationOnObject.java
 */

class SuperInvocationOnObject {
    String m() {
        return Object.super.toString();   // error: not an enclosing class: java.lang.Object
    }
}
