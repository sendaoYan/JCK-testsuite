/*
 * @test
 * @summary JLS 8.4.1 (Java SE 8): a receiver parameter may not appear in the constructor of
 *          a top level class.
 * @compile/fail/ref=ReceiverParameterTopLevelConstructor.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ReceiverParameterTopLevelConstructor.java
 */
class ReceiverParameterTopLevelConstructor {
    ReceiverParameterTopLevelConstructor(ReceiverParameterTopLevelConstructor this) { }   // error
}
