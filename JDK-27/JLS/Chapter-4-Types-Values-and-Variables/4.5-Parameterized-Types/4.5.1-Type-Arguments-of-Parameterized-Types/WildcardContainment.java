/*
 * @test
 * @summary JLS 4.5.1: containment rules for wildcard type arguments:
 *          ? extends T <= ? extends S if T <: S; ? extends T <= ?;
 *          ? super T <= ?; ? super T <= ? extends Object; T <= ? super T.
 * @run main WildcardContainment
 */

import java.util.ArrayList;
import java.util.List;

public class WildcardContainment {
    public static void main(String[] args) {
        List<? extends String> les = new ArrayList<String>();
        List<?> a = les;
        List<? extends Object> b = les;

        List<? super String> lss = new ArrayList<Object>();
        List<?> c = lss;
        List<? extends Object> d = lss;

        lss.add("hello");
        if (lss.size() != 1) throw new AssertionError("String <= ? super String");
        if (a != les || b != les || c != lss || d != lss) {
            throw new AssertionError("wildcard containment assignments");
        }
        System.out.println("PASS");
    }
}
