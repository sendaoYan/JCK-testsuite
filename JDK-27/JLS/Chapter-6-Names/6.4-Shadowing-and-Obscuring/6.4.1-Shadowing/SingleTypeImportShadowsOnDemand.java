/*
 * @test
 * @summary JLS 6.4.1: a single-type-import declaration importing a type named n
 *          shadows any type named n imported by a type-import-on-demand
 *          declaration. Here java.sql.Date shadows java.util.Date.
 * @run main SingleTypeImportShadowsOnDemand
 */

import java.util.*;
import java.sql.Date;

public class SingleTypeImportShadowsOnDemand {
    public static void main(String[] args) {
        Date d = new Date(0L);
        if (!Date.class.getName().equals("java.sql.Date")) {
            throw new AssertionError("expected java.sql.Date, got " + Date.class.getName());
        }
        if (d.getTime() != 0L) throw new AssertionError("java.sql.Date value");
        System.out.println("PASS");
    }
}
