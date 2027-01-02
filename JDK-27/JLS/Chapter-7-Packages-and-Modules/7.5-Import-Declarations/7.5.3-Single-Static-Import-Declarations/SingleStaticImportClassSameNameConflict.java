/*
 * @test
 * @summary JLS 7.5.3: if two single-static-import declarations in the same
 *          compilation unit attempt to import classes or interfaces with the
 *          same simple name, a compile-time error occurs unless they are the
 *          same class; here Entry is imported from q.Holder and java.util.Map.
 * @compile/fail/ref=SingleStaticImportClassSameNameConflict.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US q/Holder.java SingleStaticImportClassSameNameConflict.java
 */

import static q.Holder.Entry;
import static java.util.Map.Entry;

class SingleStaticImportClassSameNameConflict {
    Entry e;
}
