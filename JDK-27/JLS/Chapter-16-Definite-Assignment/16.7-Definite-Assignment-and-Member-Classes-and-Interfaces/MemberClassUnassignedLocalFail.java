/*
 * @test
 * @summary JLS 16.2.2 / 16.7: for a class C declared within the scope of a
 *          local variable V, V is definitely assigned before a member class of
 *          C iff V is definitely assigned before the declaration of C; an
 *          unassigned local read inside a member class of a local class is a
 *          compile-time error.
 * @compile/fail/ref=MemberClassUnassignedLocalFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MemberClassUnassignedLocalFail.java
 */

class MemberClassUnassignedLocalFail {
    void m() {
        int x;
        class C {
            class D {
                int y = x;   // error: variable x might not have been initialized
            }
        }
    }
}
