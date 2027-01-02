/*
 * @test
 * @summary JLS 4.3.2: getClass() returns Class<? extends |T|>, where |T| is the
 *          erasure of the receiver's static type.
 * @run main GetClassType
 */

import java.util.ArrayList;
import java.util.List;

public class GetClassType {
    public static void main(String[] args) {
        Class<? extends String> a = "x".getClass();
        if (a != String.class) throw new AssertionError("String.getClass()");

        Class<? extends int[]> b = new int[0].getClass();
        if (b != int[].class) throw new AssertionError("int[].getClass()");

        // |List<String>| is the raw type List, so the type of getClass() is
        // Class<? extends List>, not Class<? extends List<?>>.
        List<String> list = new ArrayList<String>();
        Class<? extends List> d = list.getClass();
        if (((Class<?>) d) != ArrayList.class) throw new AssertionError("List.getClass()");

        Object o = new String[0];
        Class<? extends Object[]> e = ((Object[]) o).getClass();
        if (e != String[].class) throw new AssertionError("array getClass()");

        System.out.println("PASS");
    }
}
