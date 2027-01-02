package p;

import java.lang.module.ModuleDescriptor;

public class Main {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        ModuleDescriptor md = Main.class.getModule().getDescriptor();
        ModuleDescriptor.Requires r = md.requires().stream()
                .filter(x -> x.name().equals("java.logging"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("no requires java.logging"));
        check(r.modifiers().contains(ModuleDescriptor.Requires.Modifier.TRANSITIVE),
              "requires java.logging is transitive");
        check(r.modifiers().contains(ModuleDescriptor.Requires.Modifier.STATIC),
              "requires java.logging is static");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
