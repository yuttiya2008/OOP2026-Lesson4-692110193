// Lab 3 - Task 3: move this file to src/com/campus/shop/util/
// A utility class: only static methods, and nobody can create an object.
public class PriceUtil {
    private PriceUtil() { }

    static double withVat(double price) {
        return price * (1 + Product.VAT);
    }

    static double applyDiscount(double price, int percent) {
        if (percent < 0 || percent > 100) return price;
        return price * (100 - percent) / 100;
    }

    static String toBaht(double amount) {
        return String.format("%.2f THB", amount);
    }
}
