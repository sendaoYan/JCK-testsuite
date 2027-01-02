/*
 * @test
 * @summary JLS 8.9 (Java SE 8): an enum type has no instances other than those
 *          defined by its enum constants; explicit instantiation is a
 *          compile-time error.
 * @compile/fail/ref=EnumCannotBeInstantiated.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumCannotBeInstantiated.java
 */

enum EnumColor { RED, GREEN }

class EnumCannotBeInstantiated {
    Object o = new EnumColor();   // error: enum types may not be instantiated
}
