/*
 * @test
 * @summary JLS 7.5.3: if two single-static-import declarations import the
 *          same class or interface, the duplicate declaration is ignored.
 * @compile q/Holder.java SingleStaticImportDuplicateSame.java
 * @run main SingleStaticImportDuplicateSame
 */

import static q.Holder.Entry;
import static q.Holder.Entry;

public class SingleStaticImportDuplicateSame {
    public static void main(String[] args) {
        Entry e = new Entry();
        if (!"Entry".equals(e.getClass().getSimpleName()))
            throw new AssertionError("duplicate single-static-import of same class");
        System.out.println("PASS");
    }
}
