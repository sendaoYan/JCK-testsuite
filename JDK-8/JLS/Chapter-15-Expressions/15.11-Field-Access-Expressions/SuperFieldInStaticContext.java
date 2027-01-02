/*
 * @test
 * @summary JLS 15.11.2 (Java SE 8): the forms super.f and T.super.f are valid
 *          only in an instance method, instance initializer, constructor, or
 *          the initializer of an instance variable of a class; in a static
 *          method a compile-time error occurs.
 * @compile/fail/ref=SuperFieldInStaticContext.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SuperFieldInStaticContext.java
 */

class SuperFieldBase {
    int x = 1;
}

class SuperFieldInStaticContext extends SuperFieldBase {
    static int m() {
        return super.x;   // error: non-static variable super cannot be referenced from a static context
    }
}
