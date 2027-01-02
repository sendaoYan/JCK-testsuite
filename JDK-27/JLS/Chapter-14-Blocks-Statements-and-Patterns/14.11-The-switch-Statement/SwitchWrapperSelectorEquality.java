/*
 * @test
 * @summary JLS 14.11.1.2: a case constant applies to a Character, Byte, Short,
 *          or Integer selector value after unboxing, comparing with ==.
 * @run main SwitchWrapperSelectorEquality
 */

public class SwitchWrapperSelectorEquality {
    static int integer(Integer i) {
        switch (i) {
            case 42 -> { return 1; }
            default -> { return 0; }
        }
    }

    static int character(Character c) {
        switch (c) {
            case 97 -> { return 2; }
            default -> { return 0; }
        }
    }

    static int byteSelector(Byte b) {
        switch (b) {
            case 7 -> { return 3; }
            default -> { return 0; }
        }
    }

    static int shortSelector(Short s) {
        switch (s) {
            case 1000 -> { return 4; }
            default -> { return 0; }
        }
    }

    public static void main(String[] args) {
        if (integer(Integer.valueOf(42)) != 1) throw new AssertionError("Integer 42");
        if (integer(Integer.valueOf(43)) != 0) throw new AssertionError("Integer 43");
        if (character(Character.valueOf('a')) != 2) throw new AssertionError("Character a");
        if (byteSelector(Byte.valueOf((byte) 7)) != 3) throw new AssertionError("Byte 7");
        if (shortSelector(Short.valueOf((short) 1000)) != 4) throw new AssertionError("Short 1000");
        System.out.println("PASS");
    }
}
