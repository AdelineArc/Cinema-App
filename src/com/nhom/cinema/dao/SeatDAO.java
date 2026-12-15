
package com.nhom.cinema.dao;

import com.nhom.cinema.model.Seat;
import com.nhom.cinema.config.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SeatDAO {

    // Lấy toàn bộ ghế
    public List<Seat> getAll() throws SQLException {

        List<Seat> list = new ArrayList<>();

        String sql = "SELECT * FROM seats "
                   + "ORDER BY room_id, row_label, seat_number";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Seat(
                    rs.getInt("id"),
                    rs.getInt("room_id"),
                    rs.getString("row_label"),
                    rs.getInt("seat_number"),
                    rs.getString("seat_type")
                ));
            }
        }

        return list;
    }

    // Lấy ghế theo phòng
    public List<Seat> getByRoom(int roomId) throws SQLException {

        List<Seat> list = new ArrayList<>();

        String sql = "SELECT * FROM seats WHERE room_id = ? "
                   + "ORDER BY row_label, seat_number";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, roomId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(new Seat(
                        rs.getInt("id"),
                        rs.getInt("room_id"),
                        rs.getString("row_label"),
                        rs.getInt("seat_number"),
                        rs.getString("seat_type")
                    ));
                }
            }
        }

        return list;
    }

    // Thêm ghế
    public boolean insert(Seat seat) throws SQLException {

        String sql = "INSERT INTO seats "
                   + "(room_id, row_label, seat_number, seat_type) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, seat.getRoomId());
            ps.setString(2, seat.getRowLabel());
            ps.setInt(3, seat.getSeatNumber());
            ps.setString(4, seat.getSeatType());

            return ps.executeUpdate() > 0;
        }
    }

    // Cập nhật ghế
    public boolean update(Seat seat) throws SQLException {

        String sql = "UPDATE seats SET room_id = ?, row_label = ?, "
                   + "seat_number = ?, seat_type = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, seat.getRoomId());
            ps.setString(2, seat.getRowLabel());
            ps.setInt(3, seat.getSeatNumber());
            ps.setString(4, seat.getSeatType());
            ps.setInt(5, seat.getId());

            return ps.executeUpdate() > 0;
        }
    }

    // Xóa ghế
    public boolean delete(int id) throws SQLException {

        String sql = "DELETE FROM seats WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }

    // Đồng bộ sơ đồ ghế
    public int[] synchronizeSeats(
            int roomId,
            int rowCount,
            int colCount) throws SQLException {

        if (rowCount < 1 || rowCount > 26 || colCount < 1) {
            throw new SQLException("Số hàng hoặc số cột không hợp lệ!");
        }

        int added = 0;
        int deleted = 0;

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                Set<String> existingKeys = new HashSet<>();
                List<Integer> extraSeatIds = new ArrayList<>();

                String selectSql =
                    "SELECT id, row_label, seat_number "
                  + "FROM seats WHERE room_id = ? FOR UPDATE";

                try (PreparedStatement ps =
                         conn.prepareStatement(selectSql)) {

                    ps.setInt(1, roomId);

                    try (ResultSet rs = ps.executeQuery()) {

                        while (rs.next()) {

                            int id = rs.getInt("id");
                            String rowLabel = rs.getString("row_label");
                            int seatNumber = rs.getInt("seat_number");

                            int rowIndex = -1;

                            if (rowLabel != null
                                    && rowLabel.length() == 1) {

                                char letter = Character.toUpperCase(
                                    rowLabel.charAt(0)
                                );

                                if (letter >= 'A' && letter <= 'Z') {
                                    rowIndex = letter - 'A';
                                }
                            }

                            boolean valid =
                                rowIndex >= 0
                                && rowIndex < rowCount
                                && seatNumber >= 1
                                && seatNumber <= colCount;

                            if (valid) {

                                existingKeys.add(
                                    rowIndex + "-" + seatNumber
                                );

                            } else {

                                extraSeatIds.add(id);
                            }
                        }
                    }
                }

                // Kiểm tra ghế thừa có liên kết với vé không
                String checkSql =
                    "SELECT COUNT(*) FROM tickets WHERE seat_id = ?";

                try (PreparedStatement check =
                         conn.prepareStatement(checkSql)) {

                    for (int id : extraSeatIds) {

                        check.setInt(1, id);

                        try (ResultSet rs = check.executeQuery()) {

                            if (rs.next() && rs.getInt(1) > 0) {

                                throw new SQLException(
                                    "Ghế mã " + id
                                    + " đang được sử dụng trong vé. "
                                    + "Không thể xóa ghế này."
                                );
                            }
                        }
                    }
                }

                // Xóa ghế thừa
                String deleteSql =
                    "DELETE FROM seats WHERE id = ?";

                try (PreparedStatement ps =
                         conn.prepareStatement(deleteSql)) {

                    for (int id : extraSeatIds) {
                        ps.setInt(1, id);
                        deleted += ps.executeUpdate();
                    }
                }

                // Thêm ghế còn thiếu
                String insertSql =
                    "INSERT INTO seats "
                  + "(room_id, row_label, seat_number, seat_type) "
                  + "VALUES (?, ?, ?, ?)";

                try (PreparedStatement ps =
                         conn.prepareStatement(insertSql)) {

                    for (int row = 0; row < rowCount; row++) {

                        String rowLabel =
                            String.valueOf((char) ('A' + row));

                        for (int col = 1; col <= colCount; col++) {

                            String key = row + "-" + col;

                            if (!existingKeys.contains(key)) {

                                ps.setInt(1, roomId);
                                ps.setString(2, rowLabel);
                                ps.setInt(3, col);
                                ps.setString(4, "NORMAL");

                                added += ps.executeUpdate();
                            }
                        }
                    }
                }

                conn.commit();

            } catch (SQLException ex) {

                conn.rollback();
                throw ex;

            } finally {

                conn.setAutoCommit(true);
            }
        }

        return new int[]{added, deleted};
    }
}
