/*
 * @test
 * @summary JLS 8.4.8.3 (Example 8.4.8.3-2): if the return type of an overriding
 *          method is not a subtype of the return type of the overridden method,
 *          a compile-time unchecked warning occurs under -Xlint:unchecked.
 * @compile/ref=LintUncheckedOverrideReturn.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US -Xlint:unchecked LintUncheckedOverrideReturn.java
 */
import java.util.Collection;
import java.util.List;

class StringSorter {
    List<String> toList(Collection<String> c) { return null; }
}

class Overrider extends StringSorter {
    List toList(Collection c) { return null; }   // unchecked warning: List vs List<String>
}
