/*
 * @test
 * @summary JLS 15.13.2 (Java SE 8): "It is a compile-time error if any class
 *          or interface mentioned by either U or the function type of U is
 *          not accessible from the class or interface in which the method
 *          reference expression appears."  MrefHost.Maker's function type
 *          mentions its private nested class Hidden.
 * @compile/fail/ref=MethodReferenceInaccessibleTargetType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodReferenceInaccessibleTargetType.java
 */

class MrefHost {
    private static class Hidden { Hidden() { } }
    interface Maker { Hidden get(); }
    static Hidden make() { return new Hidden(); }
}

class MethodReferenceInaccessibleTargetType {
    MrefHost.Maker m = MrefHost::make;   // error: MrefHost.Hidden has private access in MrefHost
}
