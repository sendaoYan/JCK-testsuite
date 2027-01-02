/*
 * @test
 * @summary JLS 8.9.2 (Example 8.9.2-2): the static-field self-reference
 *          restriction is avoided by populating the map in a static initializer
 *          that iterates over values(); the refactored enum compiles and runs.
 * @run main EnumStaticInitializerMapRefactor
 */

import java.util.HashMap;
import java.util.Map;

public class EnumStaticInitializerMapRefactor {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    enum Color {
        RED, GREEN, BLUE;
        static final Map<String, Color> colorMap = new HashMap<String, Color>();
        static {
            for (Color c : Color.values())
                colorMap.put(c.toString(), c);
        }
    }

    public static void main(String[] args) {
        check(Color.colorMap.size() == 3, "map populated with all three constants");
        check(Color.colorMap.get("RED") == Color.RED, "RED mapping");
        check(Color.colorMap.get("GREEN") == Color.GREEN, "GREEN mapping");
        check(Color.colorMap.get("BLUE") == Color.BLUE, "BLUE mapping");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
