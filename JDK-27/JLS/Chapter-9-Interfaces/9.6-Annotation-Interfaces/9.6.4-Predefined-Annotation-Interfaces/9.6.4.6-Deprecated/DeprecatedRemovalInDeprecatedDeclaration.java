/*
 * @test
 * @summary JLS 9.6.4.6: a removal warning is produced when a terminally
 *          deprecated element is used even if the using declaration is itself
 *          deprecated, either ordinarily or terminally.
 * @compile/ref=DeprecatedRemovalInDeprecatedDeclaration.out -XDrawDiagnostics -Xlint:deprecation,removal -J-Duser.language=en -J-Duser.country=US DeprecatedRemovalInDeprecatedDeclaration.java
 */

@Deprecated(forRemoval = true)
class OldRemovable {}

@Deprecated
class NewApi {
    void m() {
        new OldRemovable();
    }
}
