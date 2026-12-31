package pos;

import java.math.BigDecimal;

public class CartLine {

    private final int productId;
    private final String name;
    private final int qty;
    private final BigDecimal unitPrice;

    public CartLine(int productId, String name, int qty, BigDecimal unitPrice) {
        this.productId = productId;
        this.name = name;
        this.qty = qty;
        this.unitPrice = unitPrice;
    }

    public int getProductId() { return productId; }
    public String getName() { return name; }
    public int getQty() { return qty; }
    public BigDecimal getUnitPrice() { return unitPrice; }

    public BigDecimal getLineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(qty));
    }
}