// Task 3 - The util package. Do not edit.
// PriceUtil is loaded by its full name with reflection, so this test
// compiles even before you move the file.
public class UtilTest {
    static final String FILE = "src/com/campus/shop/util/PriceUtil.java";
    static final String NAME = "com.campus.shop.util.PriceUtil";
    static final Class<?>[] D = {double.class};
    static final Class<?>[] DI = {double.class, int.class};

    // Finds a method and checks that it is public static.
    static java.lang.reflect.Method publicStatic(Class<?> c, String name, Class<?>... types) {
        java.lang.reflect.Method m = Check.method(c, name, types);
        String sig = Check.signature(name, types);
        if (m == null) throw new RuntimeException("method " + sig + " not found");
        if (!Check.isPublic(m)) throw new RuntimeException(sig + " is not public - " + Check.accessOf(m.getModifiers()));
        if (!Check.isStatic(m)) throw new RuntimeException(sig + " is not static");
        return m;
    }

    public static void main(String[] args) {
        System.out.println("=== Task 3: util package ===");

        Check.test("PriceUtil.java is in src/com/campus/shop/util/ with package com.campus.shop.util;",
                () -> Check.packageLine(FILE, "com.campus.shop.util"));

        Check.test("old file src/PriceUtil.java is gone", () -> Check.exists("src/PriceUtil.java")
                ? "src/PriceUtil.java is still there - move the file, do not copy it" : null);

        Check.test("PriceUtil.java has import com.campus.shop.model.Product;", () -> {
            String src = Check.sourceOf(FILE);
            if (Check.count(src, "(?m)^\\s*import\\s+com\\.campus\\.shop\\.model\\.Product\\s*;") > 0) return null;
            return "PriceUtil uses Product.VAT, so import the class Product";
        });

        Check.test("withVat, applyDiscount and toBaht are public static and still work", () -> {
            Class<?> u = Check.need(NAME);
            java.lang.reflect.Method withVat = publicStatic(u, "withVat", D);
            java.lang.reflect.Method discount = publicStatic(u, "applyDiscount", DI);
            java.lang.reflect.Method toBaht = publicStatic(u, "toBaht", D);
            Object vat = toBaht.invoke(null, withVat.invoke(null, 15.0));
            String d = Check.same("16.05 THB", vat);
            if (d != null) return "toBaht(withVat(15.0)) " + d;
            Object off = toBaht.invoke(null, discount.invoke(null, 250.0, 20));
            d = Check.same("200.00 THB", off);
            return d == null ? null : "toBaht(applyDiscount(250.0, 20)) " + d;
        });

        Check.test("the constructor is still private", () -> {
            Class<?> u = Check.need(NAME);
            java.lang.reflect.Constructor<?>[] all = u.getDeclaredConstructors();
            if (all.length != 1) return "found " + all.length + " constructors, need exactly 1";
            if (!Check.isPrivate(all[0])) return "it is not private - nobody should create a PriceUtil object";
            return null;
        });

        Check.finish();
    }
}
