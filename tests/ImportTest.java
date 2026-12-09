// Task 5 - imports and import static in Main. Do not edit.
// Main is loaded by its full name with reflection, so this test compiles
// even before you move the file.
public class ImportTest {
    static final String FILE = "src/com/campus/shop/app/Main.java";
    static final String NAME = "com.campus.shop.app.Main";

    public static void main(String[] args) {
        System.out.println("=== Task 5: Main imports ===");

        Check.test("Main.java is in src/com/campus/shop/app/ with package com.campus.shop.app;",
                () -> Check.packageLine(FILE, "com.campus.shop.app"));

        Check.test("old file src/Main.java is gone", () -> Check.exists("src/Main.java")
                ? "src/Main.java is still there - move the file, do not copy it" : null);

        Check.test("the whole project compiles and " + NAME + " has main", () -> {
            Class<?> c = Check.need(NAME);
            java.lang.reflect.Method m = Check.method(c, "main", String[].class);
            if (m == null || !Check.isStatic(m) || !Check.isPublic(m)) {
                return "public static void main(String[] args) not found";
            }
            return null;
        });

        Check.test("import static for toBaht and withVat, and calls without the class name", () -> {
            String src = Check.sourceOf(FILE);
            String[] names = {"toBaht", "withVat"};
            for (String n : names) {
                if (Check.count(src, "(?m)^\\s*import\\s+static\\s+com\\.campus\\.shop\\.util\\.PriceUtil\\."
                        + n + "\\s*;") == 0) {
                    return "missing import static com.campus.shop.util.PriceUtil." + n + ";";
                }
                if (Check.count(src, "PriceUtil\\s*\\.\\s*" + n + "\\s*\\(") > 0) {
                    return "found PriceUtil." + n + "( - write " + n + "(...) without the class name";
                }
            }
            return null;
        });

        Check.test("no import for StoreReport, java.lang or com.campus.shop.*", () -> {
            String src = Check.sourceOf(FILE);
            if (Check.count(src, "(?m)^\\s*import\\s+(static\\s+)?[\\w.]*\\bStoreReport\\s*;") > 0) {
                return "StoreReport is in the same package - it needs no import";
            }
            if (Check.count(src, "(?m)^\\s*import\\s+(static\\s+)?java\\.lang\\.") > 0) {
                return "classes in java.lang (String, System ...) need no import";
            }
            if (Check.count(src, "(?m)^\\s*import\\s+com\\.campus\\.shop\\.\\*\\s*;") > 0) {
                return "import com.campus.shop.*; does not include sub-packages - import each class";
            }
            return null;
        });

        Check.finish();
    }
}
