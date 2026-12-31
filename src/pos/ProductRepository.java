package pos;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductRepository {

    public List<Product> findAll() throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT id, name, barcode, price, stock_qty, reorder_level FROM products ORDER BY name";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("barcode"),
                        rs.getBigDecimal("price"),
                        rs.getInt("stock_qty"),
                        rs.getInt("reorder_level")
                ));
            }
        }
        return products;
    }

    public void insert(String name, String barcode, BigDecimal price, int stockQty, int reorderLevel) throws SQLException {
        String sql = "INSERT INTO products (name, barcode, price, stock_qty, reorder_level) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, barcode);
            ps.setBigDecimal(3, price);
            ps.setInt(4, stockQty);
            ps.setInt(5, reorderLevel);
            ps.executeUpdate();
        }
    }

    public void updateStock(int id, int newQty) throws SQLException {
        String sql = "UPDATE products SET stock_qty = ? WHERE id = ?";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, newQty);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM products WHERE id = ?";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}