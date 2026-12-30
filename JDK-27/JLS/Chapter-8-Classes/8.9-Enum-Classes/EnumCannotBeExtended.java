/*
 * @test
 * @summary JLS 8.9: an enum class is implicitly final, so a class cannot extend an
 *          enum type.
 * @compile/fail/ref=EnumCannotBeExtended.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumCannotBeExtended.java
 */

enum Color {
    RED, GREEN, BLUE
}

class EnumCannotBeExtended extends Color {   // error: cannot inherit from final Color
}
