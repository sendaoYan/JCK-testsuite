/*
 * @test
 * @summary JLS 7.5.2: the PackageOrTypeName of a type-import-on-demand
 *          declaration may denote a class or interface, in which case it
 *          imports the accessible member classes and interfaces of that type.
 *          import java.util.Map.*; makes Map.Entry available by simple name.
 * @run main TypeImportOnDemandOfMemberType
 */

import java.util.Map;
import java.util.Map.*;

public class TypeImportOnDemandOfMemberType {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        Entry<String, String> e = Map.entry("k", "v");
        check("k".equals(e.getKey()), "Map.Entry imported on demand from type");
        check("v".equals(e.getValue()), "Map.Entry value");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
