/*
 * @test
 * @summary JLS 6.5.2 Example 6.5.2-1: the name org.rpgpoet.Music.wizards.length
 *          is reclassified step by step: org as a package name, org.rpgpoet as
 *          a package name, org.rpgpoet.Music as a type name, and
 *          org.rpgpoet.Music.wizards as an expression name (static field).
 * @compile Music.java Gabriel.java
 * @run main bazola.Gabriel
 */

package bazola;

public class Gabriel {
    static int n = org.rpgpoet.Music.wizards.length;

    public static void main(String[] args) {
        if (n != 4) throw new AssertionError("wizards.length expected 4, got " + n);
        System.out.println("PASS");
    }
}
