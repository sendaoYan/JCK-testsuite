/*
 * @test
 * @summary JLS 8.4.5 / 8.4.8.3 (Example 8.4.8.3-2): an overriding method whose
 *          raw return type List is return-type-substitutable for List<String>
 *          via unchecked conversion; the override produces a compile-time
 *          unchecked warning.
 * @compile/ref=UncheckedReturnTypeOverrideWarning.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US -Xlint:unchecked UncheckedReturnTypeOverrideWarning.java
 */
import java.util.List;

class StringSorter {
    List<String> toList() { return null; }
}

class Overrider extends StringSorter {
    List toList() { return null; }   // unchecked warning: return type List
}
