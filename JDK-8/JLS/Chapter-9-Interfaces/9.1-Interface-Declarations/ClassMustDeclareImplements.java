/*
 * @test
 * @summary JLS 9.1 (Java SE 8): a class type is not a subtype of an interface
 *          merely because it declares the interface's methods; the class must
 *          be declared to implement the interface.
 * @compile/fail/ref=ClassMustDeclareImplements.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ClassMustDeclareImplements.java
 */

interface Fish {
    int getNumberOfScales();
}

class Tuna {
    public int getNumberOfScales() { return 91; }
}

class ClassMustDeclareImplements {
    Fish f = new Tuna();   // error: inconvertible types
}
