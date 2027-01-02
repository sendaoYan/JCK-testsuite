/*
 * @test
 * @summary JLS 9.6.4.6: SuppressWarnings("deprecation") does not suppress a
 *          removal warning; only SuppressWarnings("removal") does.
 * @compile/ref=DeprecatedRemovalNotSuppressedByDeprecation.out -XDrawDiagnostics -Xlint:deprecation,removal -J-Duser.language=en -J-Duser.country=US DeprecatedRemovalNotSuppressedByDeprecation.java
 */

@Deprecated(forRemoval = true)
class OldRemovable {}

class DeprecatedRemovalNotSuppressedByDeprecation {
    @SuppressWarnings("deprecation")
    void m() {
        new OldRemovable();
    }
}
