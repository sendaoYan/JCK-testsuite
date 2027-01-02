/*
 * @test
 * @summary JLS 8.9.2 (Example 8.9.2-2): the static-field self-reference
 *          restriction is avoided by populating the map in a static initializer
 *          that iterates over values(); this version compiles and runs.
 * @run main EnumStaticBlockValuesRefactor
 */
import java.util.HashMap;
import java.util.Map;

public class EnumStaticBlockValuesRefactor {
    enum Color {
        RED, GREEN, BLUE;
        static final Map<String, Color> colorMap = new HashMap<>();
        static {
            for (Color c : Color.values())
                colorMap.put(c.toString(), c);
        }
    }

    public static void main(String[] args) {
        if (Color.colorMap.size() != 3) throw new AssertionError("size " + Color.colorMap.size());
        if (Color.colorMap.get("RED") != Color.RED) throw new AssertionError("RED");
        if (Color.colorMap.get("GREEN") != Color.GREEN) throw new AssertionError("GREEN");
        if (Color.colorMap.get("BLUE") != Color.BLUE) throw new AssertionError("BLUE");
        System.out.println("PASS");
    }
}
