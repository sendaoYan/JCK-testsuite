/*
 * @test
 * @summary JLS 15.12.4.2 (Java SE 8): a variable arity invocation is
 *          evaluated as if the trailing arguments formed new |T[]|{...};
 *          when the reifiable erased array type is converted to the
 *          non-reifiable type-variable array type (T[]=List<String>[]), the
 *          compiler gives an unchecked generic array creation warning.
 *          A SuppressWarnings("unchecked") annotation on the declaration
 *          isolates the declaration-site warning from 8.4.1 so the baseline
 *          contains only the call-site diagnostic.  (For an unbounded type
 *          variable T, JDK-8 javac warns only at the declaration, not at the
 *          call site.)
 * @compile/fail/ref=VarargsTypeVarUncheckedWarning.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US -Xlint:unchecked -Werror VarargsTypeVarUncheckedWarning.java
 */

import java.util.List;

class VarargsTypeVarUncheckedWarning {
    @SuppressWarnings("unchecked")
    <T extends List<String>> void f(T... xs) { }

    void m(List<String> l) {
        this.<List<String>>f(l);   // warning: unchecked generic array creation for varargs parameter
    }
}
