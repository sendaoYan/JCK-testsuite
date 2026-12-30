/*
 * @test
 * @summary JLS 8.1.4: the class Record can only be extended by a record class;
 *          extending it from a normal class is a compile-time error.
 * @compile/fail/ref=ExtendRecordClass.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ExtendRecordClass.java
 */

class ExtendRecordClass extends Record {}   // error: cannot extend Record
