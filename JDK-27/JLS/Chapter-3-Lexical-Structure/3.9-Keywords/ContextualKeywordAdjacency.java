/*
 * @test
 * @summary JLS 3.9: a contextual keyword is recognized only if not immediately
 *          adjacent to a JavaLetterOrDigit; varfilename is a single identifier
 *          even in a local variable declaration, and nonsealed is an ordinary
 *          identifier.
 * @run main ContextualKeywordAdjacency
 */
public class ContextualKeywordAdjacency {
    void m() {
        // In a local variable declaration the first three characters are
        // tentatively 'var', but the following 'f' is a JavaLetterOrDigit, so
        // the sequence is tokenized as the single identifier varfilename.
        var varfilename = 1;
        varfilename++;
        if (varfilename != 2) {
            throw new AssertionError("varfilename was not a single identifier");
        }

        int nonsealed = 0;
        if (nonsealed != 0) {
            throw new AssertionError("nonsealed identifier");
        }
    }

    public static void main(String[] args) {
        new ContextualKeywordAdjacency().m();
        System.out.println("PASS");
    }
}
