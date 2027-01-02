/*
 * @test
 * @summary JLS 6.6.1 (Java SE 8): an array type whose element type is public
 *          is accessible, and a public member of an accessible public class
 *          is accessible from another package.
 * @compile PkgHidden.java PubType.java AccessibleArrayAndMember.java
 * @run main pacc2.AccessibleArrayAndMember
 */

package pacc2;

import pacc1.PubType;

public class AccessibleArrayAndMember {
    static int passed = 0;
    static void check(boolean c, String w) { if (c) passed++; else throw new AssertionError(w); }

    public static void main(String[] args) {
        PubType[] arr = new PubType[1];
        arr[0] = new PubType();
        check(arr[0].v == 2, "array of public class and its public field are accessible");
        Object o = arr;
        check(((PubType[]) o)[0].v == 2, "accessible array type through Object");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
