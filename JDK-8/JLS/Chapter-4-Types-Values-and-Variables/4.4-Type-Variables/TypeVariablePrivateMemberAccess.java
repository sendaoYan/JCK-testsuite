/*
 * @test
 * @summary JLS 4.4 (Java SE 8, Example 4.4-1): the members of a type variable
 *          with bound C & I are the members of the intersection type; the
 *          private member mCPrivate of C is not inherited and not a member,
 *          so t.mCPrivate() is a compile-time error.
 * @compile/fail/ref=TypeVariablePrivateMemberAccess.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TypeVariablePrivateMemberAccess.java
 */

class C {
    private void mCPrivate() {}
}

interface I {}

class TypeVariablePrivateMemberAccess {
    <T extends C & I> void test(T t) {
        t.mCPrivate();
    }
}
