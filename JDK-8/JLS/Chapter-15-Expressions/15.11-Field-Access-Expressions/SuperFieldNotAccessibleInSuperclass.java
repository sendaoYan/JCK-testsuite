/*
 * @test
 * @summary JLS 15.11.2 (Java SE 8): for a field access expression super.f in
 *          class C with immediate superclass S, "If f in S is accessible from
 *          class C ... Otherwise, a compile-time error occurs."  A private
 *          field of the superclass is not accessible from C.
 * @compile/fail/ref=SuperFieldNotAccessibleInSuperclass.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SuperFieldNotAccessibleInSuperclass.java
 */

class SuperPrivateBase {
    private int f = 1;
}

class SuperFieldNotAccessibleInSuperclass extends SuperPrivateBase {
    int m() {
        return super.f;   // error: f has private access in SuperPrivateBase
    }
}
