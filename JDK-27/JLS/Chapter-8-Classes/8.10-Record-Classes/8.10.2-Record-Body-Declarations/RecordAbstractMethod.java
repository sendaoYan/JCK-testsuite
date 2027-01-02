/*
 * @test
 * @summary JLS 8.10.2: it is a compile-time error for the body of a record
 *          declaration to contain a method declaration that is abstract.
 * @compile/fail/ref=RecordAbstractMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordAbstractMethod.java
 */
record RecordAbstractMethod(int x) {
    abstract void m();   // error: abstract method in a record (javac: does.not.override.abstract)
}
