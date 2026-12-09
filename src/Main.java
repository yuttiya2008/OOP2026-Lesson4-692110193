// Lab 3 - Task 5: move this file to src/com/campus/shop/app/
public class Main {
    public static void main(String[] args) {
        Product p1 = new Product("P001", "Notebook", 59.5, 20, "Stationery");
        Product p2 = new Product("P002", "Pen", 15.0);
        Product p3 = new Product("P003", "Bag", 250.0, 3, "Bags");

        System.out.println("Products created: " + Product.getTotalProducts());
        System.out.println("Pen with VAT: " + PriceUtil.toBaht(PriceUtil.withVat(15.0)));
        System.out.println("Bag 20% off: " + PriceUtil.toBaht(PriceUtil.applyDiscount(250.0, 20)));
        System.out.print("Cheaper: ");
        Product.cheaper(p1, p2).printInfo();

        Shop s = new Shop("Campus Store");
        s.addProduct(p1);
        s.addProduct(p2);
        s.addProduct(p3);
        s.printSummary();

        StoreReport r = new StoreReport("Campus Store", new Date(7, 12, 2026));
        r.printHeader();
        r.printFooter();
    }
}
