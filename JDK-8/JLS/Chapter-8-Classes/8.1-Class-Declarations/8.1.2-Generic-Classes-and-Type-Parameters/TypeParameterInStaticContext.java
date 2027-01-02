/*
 * @test
 * @summary JLS 8.1.2 (Java SE 8): it is a compile-time error to refer to a type
 *          parameter of a generic class C in a static member of C, in a static
 *          member of any type declaration nested within C, in a static
 *          initializer of C, or in a static initializer of any class
 *          declaration nested within C.
 * @compile/fail/ref=TypeParameterInStaticContext.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TypeParameterInStaticContext.java
 */
class C<T> {
    static T x;                  // static member of C
    static class Nested1 {
        static T y;              // static member of nested type
    }
    static {
        T z = null;              // static initializer of C
    }
    static class Nested2 {
        static {
            T w = null;          // static initializer of nested class
        }
    }
}
