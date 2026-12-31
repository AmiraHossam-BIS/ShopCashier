package pos;

import java.math.BigDecimal;

public class Product {

    private int id;
    private String name;
    private String barcode;
    private BigDecimal price;
    private int stockQty;
    private int reorderLevel;

    public Product(int id, String name, String barcode, BigDecimal price, int stockQty, int reorderLevel) {
        this.id = id;
        this.name = name;
        this.barcode = barcode;
        this.price = price;
        this.stockQty = stockQty;
        this.reorderLevel = reorderLevel;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getBarcode() { return barcode; }
    public BigDecimal getPrice() { return price; }
    public int getStockQty() { return stockQty; }
    public int getReorderLevel() { return reorderLevel; }

    public boolean isLowStock() { return stockQty <= reorderLevel; }
}