/*
 * @test
 * @summary JLS 6.5.7.1 (Java SE 27): a method reference to an instance method
 *          in an early construction context of its class (before super()) is a
 *          compile-time error.
 * @compile/fail/ref=MethodRefInEarlyConstruction.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodRefInEarlyConstruction.java
 */

class MethodRefInEarlyConstruction {
    int inst() { return 1; }

    MethodRefInEarlyConstruction() {
        Runnable r = this::inst;   // error: this is not available before super()
        super();
    }
}
