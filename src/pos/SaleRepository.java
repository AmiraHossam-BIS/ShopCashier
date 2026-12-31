package pos;

import java.math.BigDecimal;
import java.sql.*;
import java.util.List;

public class SaleRepository {

    public int createSale(List<CartLine> lines) throws SQLException {
        String insertSale = "INSERT INTO sales (total) VALUES (?) RETURNING id";
        String insertItem = "INSERT INTO sale_items (sale_id, product_id, qty, unit_price) VALUES (?, ?, ?, ?)";
        String decStock = "UPDATE products SET stock_qty = stock_qty - ? WHERE id = ?";

        Connection conn = Db.getConnection();
        try {
            conn.setAutoCommit(false);

            BigDecimal total = BigDecimal.ZERO;
            for (CartLine line : lines) {
                total = total.add(line.getLineTotal());
            }

            int saleId;
            try (PreparedStatement ps = conn.prepareStatement(insertSale)) {
                ps.setBigDecimal(1, total);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    saleId = rs.getInt(1);
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(insertItem)) {
                for (CartLine line : lines) {
                    ps.setInt(1, saleId);
                    ps.setInt(2, line.getProductId());
                    ps.setInt(3, line.getQty());
                    ps.setBigDecimal(4, line.getUnitPrice());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            try (PreparedStatement ps = conn.prepareStatement(decStock)) {
                for (CartLine line : lines) {
                    ps.setInt(1, line.getQty());
                    ps.setInt(2, line.getProductId());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            conn.commit();
            return saleId;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
    }

    public int todayCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM sales WHERE created_at::date = CURRENT_DATE";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public BigDecimal todayTotal() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total), 0) FROM sales WHERE created_at::date = CURRENT_DATE";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getBigDecimal(1);
        }
    }
}