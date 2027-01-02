/*
 * @test
 * @summary JLS 14.14.2: if the Expression of an enhanced for statement has a
 *          subtype of the raw type Iterable and no type argument, the element
 *          type R is Object.
 * @run main EnhancedForRawIterable
 */

import java.util.ArrayList;
import java.util.List;

public class EnhancedForRawIterable {
    public static void main(String[] args) {
        List raw = new ArrayList();
        raw.add("a");
        raw.add("b");
        StringBuilder sb = new StringBuilder();
        for (Object o : raw) {
            sb.append(o);
        }
        if (!"ab".equals(sb.toString())) throw new AssertionError("raw Iterable: " + sb);
        System.out.println("PASS");
    }
}
