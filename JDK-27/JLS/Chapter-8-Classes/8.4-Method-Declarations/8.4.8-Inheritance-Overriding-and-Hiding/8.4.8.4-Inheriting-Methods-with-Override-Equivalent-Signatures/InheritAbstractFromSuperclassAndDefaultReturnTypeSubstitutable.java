/*
 * @test
 * @summary JLS 8.4.8.4: when a class inherits an abstract method declared in a
 *          superclass and a default method from an interface with an
 *          override-equivalent signature, the class must be abstract and one
 *          inherited method must be return-type-substitutable for the other.
 * @run main InheritAbstractFromSuperclassAndDefaultReturnTypeSubstitutable
 */
abstract class SubstitutableBase {
    abstract Number m();
}

interface SubstitutableDefault {
    default Integer m() { return 1; }
}

abstract class SubstitutableMid extends SubstitutableBase implements SubstitutableDefault {
    // legal: Integer is return-type-substitutable for Number
}

class SubstitutableImpl extends SubstitutableMid {
    @Override public Integer m() { return 2; }
}

public class InheritAbstractFromSuperclassAndDefaultReturnTypeSubstitutable {
    public static void main(String[] args) {
        SubstitutableBase b = new SubstitutableImpl();
        if (b.m().intValue() != 2) throw new AssertionError("dispatch");
        System.out.println("PASS");
    }
}
