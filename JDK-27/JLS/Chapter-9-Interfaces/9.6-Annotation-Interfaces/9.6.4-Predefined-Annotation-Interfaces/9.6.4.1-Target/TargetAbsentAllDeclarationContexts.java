/*
 * @test
 * @summary JLS 9.6.4.1: if the Target meta-annotation is not present on the
 *          declaration of an annotation interface A, then A is applicable in all declaration
 *          contexts and in no type contexts.
 * @compile TargetAbsentAllDeclarationContexts.java
 */

@interface N {}

@N
class C {
    @N int field;
    @N C() {}
    @N void method(@N int param, @N String param2) {
        @N int local = 0;
    }
    <@N T> void generic() {}
    @N record R(@N int component) {}
    enum E {
        @N CONSTANT
    }
    @N @interface Meta {}
}
