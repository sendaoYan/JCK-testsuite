/*
 * @test
 * @summary JLS 8.8.4 (Java SE 8): an explicit type argument supplied to a
 *          generic constructor invocation must be compatible with the argument;
 *          a String type argument with an int argument is a compile-time error.
 * @compile/fail/ref=GenericConstructorTypeArgumentMismatch.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US GenericConstructorTypeArgumentMismatch.java
 */

class NG {
    <T> NG(T t) {}
}

class GenericConstructorTypeArgumentMismatch {
    Object o = new <String> NG(1);   // error: int is not convertible to String
}
