/*
 * @test
 * @summary JLS 6.5.2 Example 6.5.2-1 (Java SE 8): reclassification of a
 *          contextually ambiguous name. In org.rpgpoet.Music.wizards.length:
 *          org is a PackageName, org.rpgpoet is a PackageName, org.rpgpoet.Music
 *          is a TypeName, and org.rpgpoet.Music.wizards is an ExpressionName
 *          whose type is Random[], so .length denotes the array length.
 * @compile Music.java Gabriel.java Main.java
 * @run main bazola.Main
 */

package bazola;

public class Main {
    public static void main(String[] args) {
        if (Gabriel.n != 4)
            throw new AssertionError("expected 4, got " + Gabriel.n);
        if (org.rpgpoet.Music.wizards.length != 4)
            throw new AssertionError("wizards.length");
        System.out.println("PASS");
    }
}
