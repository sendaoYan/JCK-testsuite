/*
 * @test
 * @summary JLS 3.9: recognizing the sequence requires transitive ; does not
 *          make use of RequiresModifier, so transitive is reduced to an
 *          identifier (the name of the required module) and not a contextual
 *          keyword.
 * @build transitive/* m/*
 * @run main Test
 */
public class Test {
    public static void main(String[] args) {
        System.out.println("PASS");
    }
}
