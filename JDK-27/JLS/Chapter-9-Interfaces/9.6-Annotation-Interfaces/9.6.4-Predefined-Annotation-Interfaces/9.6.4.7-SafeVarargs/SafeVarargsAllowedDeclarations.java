/*
 * @test
 * @summary JLS 9.6.4.7: SafeVarargs is applicable to static methods, final
 *          and/or private instance methods, and constructors.
 * @compile SafeVarargsAllowedDeclarations.java
 */

class SafeVarargsAllowedDeclarations {
    @SafeVarargs
    SafeVarargsAllowedDeclarations(String... s) {}

    @SafeVarargs
    private <T> void privateMethod(T... t) {}

    @SafeVarargs
    final <T> void finalMethod(T... t) {}

    @SafeVarargs
    private final <T> void privateFinalMethod(T... t) {}

    @SafeVarargs
    static <T> void staticMethod(T... t) {}
}
