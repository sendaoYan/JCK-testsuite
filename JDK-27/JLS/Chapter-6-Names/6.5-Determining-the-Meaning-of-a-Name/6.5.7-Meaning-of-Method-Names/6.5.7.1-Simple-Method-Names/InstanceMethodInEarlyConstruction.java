/*
 * @test
 * @summary JLS 6.5.7.1 (Java SE 27): a reference to an instance method in an
 *          early construction context of its class (before super()) is a
 *          compile-time error.
 * @compile/fail/ref=InstanceMethodInEarlyConstruction.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InstanceMethodInEarlyConstruction.java
 */

class InstanceMethodInEarlyConstruction {
    void inst() {}

    InstanceMethodInEarlyConstruction() {
        inst();   // error: cannot call instance method before super()
        super();
    }
}
