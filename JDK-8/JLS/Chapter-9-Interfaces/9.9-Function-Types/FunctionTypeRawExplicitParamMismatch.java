/*
 * @test
 * @summary JLS 9.9 (Java SE 8): the function type of the raw type uses the
 *          erasure of the generic function type; the erased parameter type of
 *          FR<T>.accept(T) is Object, so an explicitly typed String lambda
 *          parameter is incompatible.
 * @compile/fail/ref=FunctionTypeRawExplicitParamMismatch.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FunctionTypeRawExplicitParamMismatch.java
 */

interface FR2<T> { void accept(T t); }

class FunctionTypeRawExplicitParamMismatch {
    @SuppressWarnings("rawtypes")
    FR2 raw = (String s) -> {};   // error: raw parameter type is Object
}
