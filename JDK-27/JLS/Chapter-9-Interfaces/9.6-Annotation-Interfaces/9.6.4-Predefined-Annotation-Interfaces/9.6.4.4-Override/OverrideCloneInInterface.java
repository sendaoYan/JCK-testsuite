/*
 * @test
 * @summary JLS 9.6.4.4 (Example): Object.clone is not public, so there is no
 *          member called clone implicitly declared in an interface; using Override
 *          on clone() declared in an interface is a compile-time error.
 * @compile/fail/ref=OverrideCloneInInterface.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US OverrideCloneInInterface.java
 */

interface Quux {
    @Override Object clone();
}
