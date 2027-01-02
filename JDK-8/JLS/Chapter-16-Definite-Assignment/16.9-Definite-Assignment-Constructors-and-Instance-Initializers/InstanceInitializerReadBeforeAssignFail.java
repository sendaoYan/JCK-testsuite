/*
 * @test
 * @summary JLS 16.9 (Java SE 8): a blank final instance field declared in a
 *          class is definitely unassigned before the leftmost instance
 *          initializer, so reading it in an instance initializer is a
 *          compile-time error even if a constructor assigns it later.
 * @compile/fail/ref=InstanceInitializerReadBeforeAssignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InstanceInitializerReadBeforeAssignFail.java
 */

class InstanceInitializerReadBeforeAssignFail {
    final int f;
    {
        int x = f;   // error: variable f might not have been initialized
    }
    InstanceInitializerReadBeforeAssignFail() {
        f = 1;
    }
}
