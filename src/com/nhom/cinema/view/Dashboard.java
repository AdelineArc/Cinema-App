
package com.nhom.cinema.view;

import com.nhom.cinema.dao.UserDAO;
import com.nhom.cinema.dao.DashboardDAO;
import org.mindrot.jbcrypt.BCrypt;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Arrays;

public class Dashboard extends JFrame {

    private final JPanel content;
    private final UserDAO userDAO = new UserDAO();
    private final DashboardDAO dashboardDAO = new DashboardDAO();

    private String role;
    private int userId;

    public Dashboard(String role) {
        this(role, 0);
    }

    public Dashboard(String role, int userId) {

        this.role = role;
        this.userId = userId;

        setTitle("Group 3 Cinema - Management");
        setSize(1250, 780);
        setMinimumSize(new Dimension(1050, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel main = new JPanel(new BorderLayout());

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(210, 750));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("GROUP 3 CINEMA");
        logo.setFont(new Font("Arial", Font.BOLD, 20));
        logo.setBorder(BorderFactory.createEmptyBorder(25, 15, 25, 10));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(new JSeparator());
        sidebar.add(Box.createVerticalStrut(15));

        addMenu(sidebar, "Tổng quan");
        addMenu(sidebar, "Quản lý phim");
        addMenu(sidebar, "Khách hàng");
        addMenu(sidebar, "Phòng chiếu");
        addMenu(sidebar, "Quản lý ghế");
        addMenu(sidebar, "Suất chiếu");
        addMenu(sidebar, "Bán vé");
        addMenu(sidebar, "Bắp nước");
        addMenu(sidebar, "Lịch sử bán hàng");

        if ("Quản lý".equals(role)) {
            addMenu(sidebar, "Quản lý nhân viên");
            addMenu(sidebar, "Thống kê doanh thu");
        }

        sidebar.add(Box.createVerticalGlue());

        addMenu(sidebar, "Đổi mật khẩu");
        addMenu(sidebar, "Đăng xuất");

        sidebar.add(Box.createVerticalStrut(15));

        JPanel right = new JPanel(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel pageTitle = new JLabel("DASHBOARD");
        pageTitle.setFont(new Font("Arial", Font.BOLD, 18));

        JLabel user = new JLabel("Xin chào, " + role);

        header.add(pageTitle, BorderLayout.WEST);
        header.add(user, BorderLayout.EAST);

        content = new JPanel(new BorderLayout());
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        showHome();

        right.add(header, BorderLayout.NORTH);
        right.add(content, BorderLayout.CENTER);

        main.add(sidebar, BorderLayout.WEST);
        main.add(right, BorderLayout.CENTER);

        setContentPane(main);
    }

    public int getUserId() {
        return userId;
    }

    public String getRole() {
        return role;
    }

    // ================= MENU =================

    private void addMenu(JPanel sidebar, String name) {

        JButton button = new JButton(name);

        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(210, 40));
        button.setPreferredSize(new Dimension(210, 40));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.addActionListener(e -> {

            if ("Đăng xuất".equals(name)) {

                int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "Bạn có chắc chắn muốn đăng xuất?",
                        "Đăng xuất",
                        JOptionPane.YES_NO_OPTION
                );

                if (confirm == JOptionPane.YES_OPTION) {
                    new LoginFrame().setVisible(true);
                    dispose();
                }

            } else if ("Đổi mật khẩu".equals(name)) {

                changePassword();

            } else {
                showModule(name);
            }
        });

        sidebar.add(button);
    }

    // ================= DOI MAT KHAU =================

    private void changePassword() {

        if (userId <= 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không xác định được tài khoản đang đăng nhập.",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        JPasswordField currentPasswordField = new JPasswordField(20);
        JPasswordField newPasswordField = new JPasswordField(20);
        JPasswordField confirmPasswordField = new JPasswordField(20);

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));

        panel.add(new JLabel("Mật khẩu hiện tại:"));
        panel.add(currentPasswordField);

        panel.add(new JLabel("Mật khẩu mới:"));
        panel.add(newPasswordField);

        panel.add(new JLabel("Xác nhận mật khẩu mới:"));
        panel.add(confirmPasswordField);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Đổi mật khẩu",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        char[] currentChars = currentPasswordField.getPassword();
        char[] newChars = newPasswordField.getPassword();
        char[] confirmChars = confirmPasswordField.getPassword();

        try {

            String currentPassword = new String(currentChars);
            String newPassword = new String(newChars);
            String confirmPassword = new String(confirmChars);

            if (currentPassword.isEmpty()
                    || newPassword.isEmpty()
                    || confirmPassword.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Vui lòng nhập đầy đủ thông tin.",
                        "Thông báo",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (newPassword.length() < 8) {

                JOptionPane.showMessageDialog(
                        this,
                        "Mật khẩu mới phải có ít nhất 8 ký tự.",
                        "Thông báo",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (!newPassword.equals(confirmPassword)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Mật khẩu xác nhận không khớp.",
                        "Thông báo",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (currentPassword.equals(newPassword)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Mật khẩu mới phải khác mật khẩu hiện tại.",
                        "Thông báo",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            updatePassword(currentPassword, newPassword);

        } finally {
            Arrays.fill(currentChars, '\0');
            Arrays.fill(newChars, '\0');
            Arrays.fill(confirmChars, '\0');

            currentPasswordField.setText("");
            newPasswordField.setText("");
            confirmPasswordField.setText("");
        }
    }

    private void updatePassword(String currentPassword, String newPassword) {

        try {

            String currentHash = userDAO.findActivePasswordHash(userId);

            if (currentHash == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Không tìm thấy tài khoản hoặc tài khoản đã bị khóa.",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            if (!BCrypt.checkpw(currentPassword, currentHash)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Mật khẩu hiện tại không chính xác.",
                        "Thông báo",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            String newHash = BCrypt.hashpw(
                    newPassword,
                    BCrypt.gensalt(12)
            );

            boolean updated = userDAO.updatePasswordHash(userId, newHash);

            if (updated) {
                JOptionPane.showMessageDialog(
                        this,
                        "Đổi mật khẩu thành công!",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Không thể cập nhật mật khẩu.",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi database: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Không thể xử lý mật khẩu. Vui lòng kiểm tra lại.",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ================= TONG QUAN =================

    private void showHome() {

        content.removeAll();

        JPanel home = new JPanel();
        home.setLayout(new BoxLayout(home, BoxLayout.Y_AXIS));

        JLabel welcome = new JLabel("Welcome to Group 3 Cinema!");
        welcome.setFont(new Font("Arial", Font.BOLD, 25));
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Tổng quan hoạt động rạp chiếu phim"
        );
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel cards = new JPanel(new GridLayout(2, 2, 15, 15));
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        cards.setAlignmentX(Component.LEFT_ALIGNMENT);

        try {

            String movieCount = String.valueOf(dashboardDAO.countMovies());
            String roomCount = String.valueOf(dashboardDAO.countRooms());
            String ticketCount = String.valueOf(dashboardDAO.countTickets());

            String revenue = formatNumber(
                    dashboardDAO.getTotalRevenue()
            );

            cards.add(createCard("Số lượng phim", movieCount));
            cards.add(createCard("Số lượng phòng chiếu", roomCount));
            cards.add(createCard("Số vé đã bán", ticketCount));
            cards.add(createCard("Tổng doanh thu", revenue));

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Không thể tải dữ liệu tổng quan: " + e.getMessage(),
                    "Lỗi database",
                    JOptionPane.ERROR_MESSAGE
            );

            cards.add(createCard("Số lượng phim", "N/A"));
            cards.add(createCard("Số lượng phòng chiếu", "N/A"));
            cards.add(createCard("Số vé đã bán", "N/A"));
            cards.add(createCard("Tổng doanh thu", "N/A"));
        }

        JLabel recent = new JLabel("QUẢN LÝ HỆ THỐNG");
        recent.setFont(new Font("Arial", Font.BOLD, 17));
        recent.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel recentText = new JLabel(
                "Chọn chức năng ở thanh menu bên trái để bắt đầu."
        );
        recentText.setAlignmentX(Component.LEFT_ALIGNMENT);

        home.add(welcome);
        home.add(Box.createVerticalStrut(8));
        home.add(subtitle);
        home.add(Box.createVerticalStrut(25));
        home.add(cards);
        home.add(Box.createVerticalStrut(30));
        home.add(recent);
        home.add(Box.createVerticalStrut(10));
        home.add(recentText);

        content.add(home, BorderLayout.CENTER);

        content.revalidate();
        content.repaint();
    }

    // ================= FORMAT SO LIEU =================

    private String formatNumber(double number) {

        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
        nf.setMaximumFractionDigits(0);

        return nf.format(number);
    }

    // ================= THE THONG KE =================

    private JPanel createCard(String title, String value) {

        JPanel card = new JPanel(new BorderLayout(10, 15));
        card.setBorder(BorderFactory.createTitledBorder(title));

        JLabel number = new JLabel(value);
        number.setFont(new Font("Arial", Font.BOLD, 26));
        number.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(number, BorderLayout.CENTER);

        return card;
    }

    // ================= HIEN THI MODULE =================

    private void showModule(String name) {

        if ("Tổng quan".equals(name)) {
            showHome();
            return;
        }

        content.removeAll();

        if ("Quản lý phim".equals(name)) {
            content.add(new MoviePanel(), BorderLayout.CENTER);
        }

        else if ("Khách hàng".equals(name)) {
            content.add(new CustomerPanel(), BorderLayout.CENTER);
        }

        else if ("Phòng chiếu".equals(name)) {
            content.add(new RoomPanel(), BorderLayout.CENTER);
        }

        else if ("Quản lý ghế".equals(name)) {
            content.add(new SeatPanel(), BorderLayout.CENTER);
        }

        else if ("Suất chiếu".equals(name)) {
            content.add(new ShowtimePanel(), BorderLayout.CENTER);
        }

        else if ("Bán vé".equals(name)) {
            content.add(new TicketPanel(userId), BorderLayout.CENTER);
        }

        else if ("Bắp nước".equals(name)) {
            content.add(new ProductPanel(), BorderLayout.CENTER);
        }

        else if ("Lịch sử bán hàng".equals(name)) {
            content.add(new SalesHistoryPanel(), BorderLayout.CENTER);
        }

        else if ("Thống kê doanh thu".equals(name)) {
            content.add(new RevenueStatisticsPanel(), BorderLayout.CENTER);
        }

        else if ("Quản lý nhân viên".equals(name)) {
            content.add(new UserManagementPanel(), BorderLayout.CENTER);
        }

        else {

            JPanel panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

            JLabel title = new JLabel(name);
            title.setFont(new Font("Arial", Font.BOLD, 25));

            JLabel description = new JLabel(
                    "Chức năng " + name + " đang được xây dựng."
            );

            panel.add(title);
            panel.add(Box.createVerticalStrut(15));
            panel.add(description);

            content.add(panel, BorderLayout.CENTER);
        }

        content.revalidate();
        content.repaint();
    }
}
