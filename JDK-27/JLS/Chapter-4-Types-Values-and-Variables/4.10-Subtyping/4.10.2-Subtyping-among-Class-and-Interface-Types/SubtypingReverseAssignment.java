/*
 * @test
 * @summary JLS 4.10.2: subtyping is not symmetric; a supertype value cannot be
 *          assigned to a subtype variable. E implements A but not C, so E is
 *          not a subtype of C.
 * @compile/fail/ref=SubtypingReverseAssignment.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SubtypingReverseAssignment.java
 */

interface A {}
interface B extends A {}
class C implements B {}
class E implements A {}

public class SubtypingReverseAssignment {
    void m() {
        C c = new E();
    }
}
