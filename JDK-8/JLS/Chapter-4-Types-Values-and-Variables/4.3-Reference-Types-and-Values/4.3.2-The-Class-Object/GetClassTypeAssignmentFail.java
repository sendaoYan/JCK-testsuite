/*
 * @test
 * @summary JLS 4.3.2 (Java SE 8): the type of getClass() is Class<? extends
 *          |T|>, where |T| is the erasure of the static type T of the
 *          receiver; for a String receiver the type is Class<? extends
 *          String>, which is not assignable to Class<String>.
 * @compile/fail/ref=GetClassTypeAssignmentFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US GetClassTypeAssignmentFail.java
 */

class GetClassTypeAssignmentFail {
    void m() {
        Class<String> c = "x".getClass();
    }
}
