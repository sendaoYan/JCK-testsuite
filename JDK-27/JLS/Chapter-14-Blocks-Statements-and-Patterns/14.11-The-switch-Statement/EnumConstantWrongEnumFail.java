/*
 * @test
 * @summary JLS 14.11.1: a case constant that names an enum constant must have
 *          a type that is assignment compatible with the selector type.
 * @compile/fail/ref=EnumConstantWrongEnumFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumConstantWrongEnumFail.java
 */

class EnumConstantWrongEnumFail {
    enum E { A }
    enum E2 { A }

    void m(E e) {
        switch (e) {
            case E2.A -> { }
        }
    }
}
