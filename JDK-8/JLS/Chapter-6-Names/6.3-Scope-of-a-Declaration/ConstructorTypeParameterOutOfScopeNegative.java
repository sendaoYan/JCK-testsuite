/*
 * @test
 * @summary JLS 6.3 (Java SE 8): the scope of a constructor's type parameter
 *          excludes other declarations, so a type parameter of a constructor
 *          is not in scope in a method of the class.
 * @compile/fail/ref=ConstructorTypeParameterOutOfScopeNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConstructorTypeParameterOutOfScopeNegative.java
 */

class ConstructorTypeParameterOutOfScopeNegative<T> {
    <U> ConstructorTypeParameterOutOfScopeNegative(U u) { }

    void m() {
        U x;   // error: cannot find symbol class U
    }
}
