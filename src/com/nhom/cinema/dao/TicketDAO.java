package com.nhom.cinema.dao;

import com.nhom.cinema.config.DBConnection;
import com.nhom.cinema.model.Ticket;
import com.nhom.cinema.model.Product;
import com.nhom.cinema.model.Seat;
import com.nhom.cinema.model.SaleItem;

import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TicketDAO {

    public List<Ticket> getByShowtime(int showtimeId)
            throws SQLException {

        List<Ticket> list = new ArrayList<>();

        String sql = "SELECT * FROM tickets "
                   + "WHERE showtime_id = ? ORDER BY seat_id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, showtimeId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Ticket(
                        rs.getInt("id"),
                        rs.getInt("invoice_id"),
                        rs.getInt("showtime_id"),
                        rs.getInt("seat_id"),
                        rs.getBigDecimal("price")
                    ));
                }
            }
        }

        return list;
    }

    public boolean isSeatSold(int showtimeId, int seatId)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM tickets "
                   + "WHERE showtime_id = ? AND seat_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, showtimeId);
            ps.setInt(2, seatId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    public boolean insert(Ticket ticket) throws SQLException {

        String sql = "INSERT INTO tickets "
                   + "(invoice_id, showtime_id, seat_id, price) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, ticket.getInvoiceId());
            ps.setInt(2, ticket.getShowtimeId());
            ps.setInt(3, ticket.getSeatId());
            ps.setBigDecimal(4, ticket.getPrice());

            return ps.executeUpdate() > 0;
        }
    }

    public List<Ticket> getByInvoice(int invoiceId)
            throws SQLException {

        List<Ticket> list = new ArrayList<>();

        String sql = "SELECT * FROM tickets "
                   + "WHERE invoice_id = ? ORDER BY id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, invoiceId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Ticket(
                        rs.getInt("id"),
                        rs.getInt("invoice_id"),
                        rs.getInt("showtime_id"),
                        rs.getInt("seat_id"),
                        rs.getBigDecimal("price")
                    ));
                }
            }
        }

        return list;
    }

    // Lấy danh sách ghế đã bán theo suất chiếu
    public Set<Integer> getSoldSeatIds(int showtimeId)
            throws SQLException {

        Set<Integer> sold = new HashSet<>();

        String sql = "SELECT seat_id FROM tickets "
                   + "WHERE showtime_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, showtimeId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sold.add(rs.getInt("seat_id"));
                }
            }
        }

        return sold;
    }

    // Lấy danh sách sản phẩm
    public List<Product> getProducts() throws SQLException {

        List<Product> list = new ArrayList<>();

        String sql = "SELECT id, name, price, stock "
                   + "FROM products ORDER BY id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Product(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getBigDecimal("price"),
                    rs.getInt("stock")
                ));
            }
        }

        return list;
    }

    // Tạo hóa đơn, lưu vé và cập nhật kho trong một transaction
    public int createSale(
            int userId,
            int showtimeId,
            int roomId,
            Integer customerId,
            List<Seat> seats,
            List<SaleItem> products
    ) throws SQLException {

        String lockSql =
                "SELECT room_id, base_price "
                + "FROM showtimes WHERE id = ? FOR UPDATE";

        String invoiceSql =
                "INSERT INTO invoices "
                + "(user_id, customer_id, total_amount) "
                + "VALUES (?, ?, ?)";

        String checkSql =
                "SELECT COUNT(*) FROM tickets "
                + "WHERE showtime_id = ? AND seat_id = ?";

        String seatCheckSql =
                "SELECT id FROM seats WHERE id = ? AND room_id = ?";

        String ticketSql =
                "INSERT INTO tickets "
                + "(invoice_id, showtime_id, seat_id, price) "
                + "VALUES (?, ?, ?, ?)";

        String productLockSql =
                "SELECT name, price, stock FROM products "
                + "WHERE id = ? FOR UPDATE";

        String itemSql =
                "INSERT INTO invoice_items "
                + "(invoice_id, product_id, quantity, unit_price) "
                + "VALUES (?, ?, ?, ?)";

        String stockSql =
                "UPDATE products SET stock = stock - ? "
                + "WHERE id = ? AND stock >= ?";

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                int actualRoomId;
                BigDecimal ticketPrice;

                // Khóa suất chiếu và lấy giá vé hiện tại
                try (PreparedStatement ps =
                             conn.prepareStatement(lockSql)) {

                    ps.setInt(1, showtimeId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException(
                                    "Suất chiếu không tồn tại!"
                            );
                        }

                        actualRoomId = rs.getInt("room_id");
                        ticketPrice = rs.getBigDecimal("base_price");
                    }
                }

                if (actualRoomId != roomId) {
                    throw new SQLException(
                            "Phòng chiếu đã thay đổi!"
                    );
                }

                if (seats == null || seats.isEmpty()) {
                    throw new SQLException("Chưa chọn ghế!");
                }

                // Kiểm tra ghế trùng, ghế thuộc phòng và ghế đã bán
                Set<Integer> checkedIds = new HashSet<>();

                try (PreparedStatement seatPs =
                             conn.prepareStatement(seatCheckSql);
                     PreparedStatement checkPs =
                             conn.prepareStatement(checkSql)) {

                    for (Seat seat : seats) {

                        if (!checkedIds.add(seat.getId())) {
                            throw new SQLException(
                                    "Danh sách ghế bị trùng!"
                            );
                        }

                        seatPs.setInt(1, seat.getId());
                        seatPs.setInt(2, actualRoomId);

                        try (ResultSet rs = seatPs.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException(
                                        "Ghế không thuộc phòng chiếu!"
                                );
                            }
                        }

                        checkPs.setInt(1, showtimeId);
                        checkPs.setInt(2, seat.getId());

                        try (ResultSet rs = checkPs.executeQuery()) {
                            if (rs.next() && rs.getInt(1) > 0) {
                                throw new SQLException(
                                        "Ghế "
                                        + seat.getRowLabel()
                                        + seat.getSeatNumber()
                                        + " đã được bán!"
                                );
                            }
                        }
                    }
                }

                BigDecimal ticketTotal = ticketPrice.multiply(
                        BigDecimal.valueOf(seats.size())
                );

                // Kiểm tra sản phẩm và tồn kho
                BigDecimal productTotal = BigDecimal.ZERO;

                try (PreparedStatement ps =
                             conn.prepareStatement(productLockSql)) {

                    for (SaleItem item : products) {

                        ps.setInt(1, item.getId());

                        try (ResultSet rs = ps.executeQuery()) {

                            if (!rs.next()) {
                                throw new SQLException(
                                        "Sản phẩm không còn tồn tại: "
                                        + item.getName()
                                );
                            }

                            String actualName = rs.getString("name");
                            BigDecimal actualPrice =
                                    rs.getBigDecimal("price");
                            int actualStock = rs.getInt("stock");

                            if (item.getQuantity() <= 0) {
                                throw new SQLException(
                                        "Số lượng sản phẩm không hợp lệ!"
                                );
                            }

                            if (actualStock < item.getQuantity()) {
                                throw new SQLException(
                                        "Không đủ tồn kho cho "
                                        + actualName
                                        + ". Còn lại: " + actualStock
                                );
                            }

                            item.setName(actualName);
                            item.setPrice(actualPrice);

                            productTotal = productTotal.add(
                                    actualPrice.multiply(
                                            BigDecimal.valueOf(
                                                    item.getQuantity()
                                            )
                                    )
                            );
                        }
                    }
                }

                BigDecimal grandTotal =
                        ticketTotal.add(productTotal);

                // Tạo hóa đơn
                int invoiceId;

                try (PreparedStatement ps = conn.prepareStatement(
                        invoiceSql,
                        Statement.RETURN_GENERATED_KEYS
                )) {

                    ps.setInt(1, userId);

                    if (customerId == null) {
                        ps.setNull(2, Types.INTEGER);
                    } else {
                        ps.setInt(2, customerId);
                    }

                    ps.setBigDecimal(3, grandTotal);
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException(
                                    "Không tạo được hóa đơn!"
                            );
                        }

                        invoiceId = rs.getInt(1);
                    }
                }

                // Lưu vé
                try (PreparedStatement ps =
                             conn.prepareStatement(ticketSql)) {

                    for (Seat seat : seats) {
                        ps.setInt(1, invoiceId);
                        ps.setInt(2, showtimeId);
                        ps.setInt(3, seat.getId());
                        ps.setBigDecimal(4, ticketPrice);
                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                // Lưu chi tiết hóa đơn và trừ tồn kho
                try (PreparedStatement itemPs =
                             conn.prepareStatement(itemSql);
                     PreparedStatement stockPs =
                             conn.prepareStatement(stockSql)) {

                    for (SaleItem item : products) {

                        itemPs.setInt(1, invoiceId);
                        itemPs.setInt(2, item.getId());
                        itemPs.setInt(3, item.getQuantity());
                        itemPs.setBigDecimal(4, item.getPrice());
                        itemPs.executeUpdate();

                        stockPs.setInt(1, item.getQuantity());
                        stockPs.setInt(2, item.getId());
                        stockPs.setInt(3, item.getQuantity());

                        int updated = stockPs.executeUpdate();

                        if (updated == 0) {
                            throw new SQLException(
                                    "Không thể cập nhật tồn kho: "
                                    + item.getName()
                            );
                        }
                    }
                }

                conn.commit();
                return invoiceId;

            } catch (SQLException ex) {
                conn.rollback();
                throw ex;

            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}