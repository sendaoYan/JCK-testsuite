/*
 * @test
 * @summary JLS 4.5.2 (Java SE 8): a static member declared in a generic type
 *          declaration must be referred to using the non-generic type that
 *          corresponds to the generic type; referring to it through a
 *          parameterized type is a compile-time error.
 * @compile/fail/ref=StaticMemberViaParameterizedType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticMemberViaParameterizedType.java
 */

class Generic<T> {
    static int count;
}

class StaticMemberViaParameterizedType {
    int m() {
        return Generic<String>.count;   // error: static member via parameterized type
    }
}
