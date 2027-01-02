/*
 * @test
 * @summary JLS 8.1.6 (Java SE 8): a ClassBodyDeclaration may be a stray
 *          semicolon; such semicolons declare no members.
 * @run main StraySemicolonInClassBody
 */
class Stray {
    ;
    int x = 7;
    ;
    void m() { }
    ;
}
public class StraySemicolonInClassBody {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }
    public static void main(String[] args) throws Exception {
        Stray s = new Stray();
        check(s.x == 7, "field declared among stray semicolons");
        s.m();
        check(Stray.class.getDeclaredFields().length == 1, "stray semicolons declare no fields");
        check(Stray.class.getDeclaredMethods().length == 1, "stray semicolons declare no methods");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
