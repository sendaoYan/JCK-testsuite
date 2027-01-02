/*
 * @test
 * @summary JLS 14.17: it is a compile-time error if the return target of a
 *          return statement is a constructor and the return statement appears
 *          in the prologue of this constructor.
 * @compile/fail/ref=ConstructorPrologueReturnFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConstructorPrologueReturnFail.java
 */

class ConstructorPrologueReturnFail {
    ConstructorPrologueReturnFail() {
        return;
        this(1);
    }

    ConstructorPrologueReturnFail(int x) { }
}
