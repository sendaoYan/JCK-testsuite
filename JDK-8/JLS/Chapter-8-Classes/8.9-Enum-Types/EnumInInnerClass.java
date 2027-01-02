/*
 * @test
 * @summary JLS 8.9 (Java SE 8): a nested enum type is implicitly static, so it
 *          is a compile-time error to declare an enum type in the body of an
 *          inner class.
 * @compile/fail/ref=EnumInInnerClass.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumInInnerClass.java
 */

class EnumInInnerOuter {
    class Inner {
        enum E { A }   // error: enum types must be static; inner classes cannot declare static members
    }
}
