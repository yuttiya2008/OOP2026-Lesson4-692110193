// Task 4 - StoreReport and the two Dates. Do not edit.
// StoreReport is loaded by its full name with reflection, so this test
// compiles even before you move the file. The test is in another package,
// so it uses setAccessible(true) to call members that are not public.
public class AppTest {
    static final String FILE = "src/com/campus/shop/app/StoreReport.java";
    static final String NAME = "com.campus.shop.app.StoreReport";
    static final String DATE = "com.campus.shop.model.Date";

    static Object makeReport() throws Exception {
        Class<?> r = Check.need(NAME);
        Class<?> d = Check.need(DATE);
        Object day = Check.create(d, new Class<?>[] {int.class, int.class, int.class}, 7, 12, 2026);
        return Check.create(r, new Class<?>[] {String.class, d}, "Campus Store", day);
    }

    static java.lang.reflect.Method method(Class<?> c, String name) {
        java.lang.reflect.Method m = Check.method(c, name);
        if (m == null) throw new RuntimeException("method " + name + "() not found");
        m.setAccessible(true);
        return m;
    }

    public static void main(String[] args) {
        System.out.println("=== Task 4: StoreReport ===");

        Check.test("StoreReport.java is in src/com/campus/shop/app/ with package com.campus.shop.app;",
                () -> Check.packageLine(FILE, "com.campus.shop.app"));

        Check.test("old file src/StoreReport.java is gone", () -> Check.exists("src/StoreReport.java")
                ? "src/StoreReport.java is still there - move the file, do not copy it" : null);

        Check.test("field saleDay is OUR Date (" + DATE + ")", () -> {
            Class<?> r = Check.need(NAME);
            java.lang.reflect.Field f = Check.field(r, "saleDay");
            if (f == null) return "field saleDay not found";
            return Check.same(DATE, f.getType().getName());
        });

        Check.test("printHeader() prints === Campus Store (7/12/2026) ===", () -> {
            Object report = makeReport();
            java.lang.reflect.Method header = method(report.getClass(), "printHeader");
            String out = Check.captureOut(() -> header.invoke(report));
            return Check.sameLines(new String[] {"=== Campus Store (7/12/2026) ==="}, out);
        });

        Check.test("printedAtMillis() uses Java's Date by its full name java.util.Date", () -> {
            String src = Check.sourceOf(FILE);
            if (Check.count(src, "(?m)^\\s*import\\s+java\\.util\\.Date\\s*;") > 0) {
                return "remove import java.util.Date; - write java.util.Date in full instead";
            }
            Object report = makeReport();
            java.lang.reflect.Method m = method(report.getClass(), "printedAtMillis");
            long got = ((Number) m.invoke(report)).longValue();
            long now = System.currentTimeMillis();
            if (Math.abs(got - now) > 5000) {
                return "returned " + got + ", but the time now is " + now;
            }
            return null;
        });

        Check.finish();
    }
}
