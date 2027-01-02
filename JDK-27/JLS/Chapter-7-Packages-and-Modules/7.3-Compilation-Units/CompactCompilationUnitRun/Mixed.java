/*
 * @test
 * @summary JLS 7.3: a compact compilation unit implicitly declares a top
 *          level class whose members are its fields, classes and methods; it
 *          implicitly imports every public type exported by java.base, so
 *          Optional is available by simple name; its implicit class is in the
 *          unnamed package.
 * @run main Mixed
 */
import java.util.List;

List<String> l = List.of("a");
int y = 2;

class Inner {}

void main() {
    String s = l + " " + y + " " + Optional.empty();
    if (!"[a] 2 Optional.empty".equals(s)) throw new AssertionError(s);
    String pkg = Inner.class.getPackageName();
    if (!pkg.isEmpty()) throw new AssertionError("package: " + pkg);
    System.out.println(s);
}
