/*
 * @test
 * @summary JLS 10.3 (Java SE 8): an array's length is available as a final
 *          instance variable length; assigning to it is a compile-time error.
 *          (JDK-8 Class reflection does not expose array length/clone members:
 *          int[].class.getField("length") throws NoSuchFieldException, so the
 *          final modifier is verified through this compile-time check.)
 * @compile/fail/ref=ArrayLengthNotAssignable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ArrayLengthNotAssignable.java
 */

class ArrayLengthNotAssignable {
    void m(int[] a) {
        a.length = 5;   // error: length is final
    }
}
