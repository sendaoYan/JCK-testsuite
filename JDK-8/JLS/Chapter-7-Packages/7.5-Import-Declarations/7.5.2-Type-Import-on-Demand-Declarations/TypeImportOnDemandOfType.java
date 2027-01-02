/*
 * @test
 * @summary JLS 7.5.2 (Java SE 8): a type-import-on-demand declaration may name
 *          a type; import java.util.Map.*; makes the accessible member type
 *          Map.Entry available as Entry.
 * @run main TypeImportOnDemandOfType
 */

import java.util.Map.*;

public class TypeImportOnDemandOfType {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        Entry<String, String> e = new java.util.AbstractMap.SimpleEntry<String, String>("k", "v");
        check(Entry.class == java.util.Map.Entry.class, "Entry is java.util.Map.Entry");
        check("k".equals(e.getKey()), "imported member type usable");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
