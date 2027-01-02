/*
 * @test
 * @summary JLS 8.4.1 (Java SE 8): the declaration of a variable arity method
 *          whose element type is non-reifiable produces no unchecked warning
 *          when annotated with the SafeVarargs annotation.
 * @compile -Xlint:unchecked -Werror VarargsSafeVarargsNoWarning.java
 */
import java.util.ArrayList;
import java.util.List;

class VarargsSafeVarargsNoWarning {
    @SafeVarargs
    static void safe(List<String>... x) { }
    void use() {
        safe(new ArrayList<String>());
    }
}
