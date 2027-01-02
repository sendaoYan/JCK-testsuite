/*
 * @test
 * @summary JLS 8.4.5 (Example 8.4.8.3-2) (Java SE 8): a return type R1 that can
 *          be converted to a subtype of the overridden return type R2 by
 *          unchecked conversion is return-type-substitutable for R2, and the
 *          overriding method produces a compile-time unchecked warning.
 * @compile/fail/ref=UncheckedReturnTypeOverrideWarning.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US -Xlint:unchecked -Werror UncheckedReturnTypeOverrideWarning.java
 */
import java.util.Collection;
import java.util.List;

class StringSorter {
    List<String> toList(Collection<String> c) { return null; }
}
class Overrider extends StringSorter {
    List toList(Collection c) { return null; }   // unchecked override warning
}
