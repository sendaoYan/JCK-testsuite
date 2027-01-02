/*
 * @test
 * @summary JLS 15.11.1 (Java SE 8): "If the identifier does not name an
 *          accessible member field in type T, then the field access is
 *          undefined and a compile-time error occurs."
 * @compile/fail/ref=UndefinedFieldAccess.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UndefinedFieldAccess.java
 */

class FieldHolder {
    int x;
}

class UndefinedFieldAccess {
    int m(FieldHolder h) {
        return h.nosuch;   // error: cannot find symbol: variable nosuch
    }
}
