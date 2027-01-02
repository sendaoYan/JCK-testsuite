/*
 * @test
 * @summary JLS 9.6.4.6: Deprecated marks a declaration for which use is
 *          discouraged; use of a deprecated declaration produces a deprecation
 *          warning unless suppressed, forRemoval=true produces a removal
 *          warning, and uses within the same outermost class do not warn.
 * @compile/ref=DeprecatedAnnotation.out -XDrawDiagnostics -Xlint:deprecation,removal -J-Duser.language=en -J-Duser.country=US DeprecatedAnnotation.java
 */

@Deprecated
class OldApi {}

@Deprecated(forRemoval = true)
class OldRemovable {}

class DeprecatedAnnotation {
    @SuppressWarnings("deprecation")
    void suppressed() { new OldApi(); }

    void unsuppressed() { new OldApi(); }
}

class RemovalUse {
    void use() { new OldRemovable(); }
}

class SameOutermostClass {
    @Deprecated
    void old() {}

    void use() { old(); }   // no warning: deprecated declaration is in the same outermost class
}
