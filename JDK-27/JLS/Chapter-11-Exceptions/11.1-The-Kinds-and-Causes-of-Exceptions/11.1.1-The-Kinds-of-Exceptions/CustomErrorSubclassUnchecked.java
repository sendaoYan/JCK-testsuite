/*
 * @test
 * @summary JLS 11.1.1: Error and all its subclasses are unchecked exception
 *          classes and are exempt from compile-time checking, including a
 *          user-defined direct subclass of Error.
 * @compile CustomErrorSubclassUnchecked.java
 */

class MyError extends Error {
}

class CustomErrorSubclassUnchecked {
    void n() {
        throw new MyError();   // legal: MyError is an unchecked exception class
    }
}
