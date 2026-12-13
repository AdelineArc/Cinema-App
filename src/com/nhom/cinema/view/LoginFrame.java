
package com.nhom.cinema.view;

import com.nhom.cinema.dao.UserDAO;
import com.nhom.cinema.model.User;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import org.mindrot.jbcrypt.BCrypt;

public class LoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JLabel lblStatus;

    private final UserDAO userDAO = new UserDAO();

    public LoginFrame() {

        setTitle("Group 3 Cinema | Login");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        setContentPane(createMainPanel());
    }

    private JPanel createMainPanel() {

        JPanel main = new JPanel(new GridBagLayout());

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));

        JLabel title = new JLabel("GROUP 3 CINEMA");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Hệ thống quản lý rạp chiếu phim");
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel userLabel = new JLabel("Tên đăng nhập");
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtUsername = new JTextField();
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        JLabel passLabel = new JLabel("Mật khẩu");
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtPassword = new JPasswordField();
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        btnLogin = new JButton("Đăng nhập");
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        btnLogin.addActionListener(e -> dangNhap());

        lblStatus = new JLabel(" ");
        lblStatus.setForeground(Color.RED);
        lblStatus.setAlignmentX(Component.CENTER_ALIGNMENT);

        form.add(title);
        form.add(Box.createVerticalStrut(5));
        form.add(subtitle);
        form.add(Box.createVerticalStrut(25));

        form.add(userLabel);
        form.add(Box.createVerticalStrut(5));
        form.add(txtUsername);
        form.add(Box.createVerticalStrut(15));

        form.add(passLabel);
        form.add(Box.createVerticalStrut(5));
        form.add(txtPassword);
        form.add(Box.createVerticalStrut(20));

        form.add(btnLogin);
        form.add(Box.createVerticalStrut(10));
        form.add(lblStatus);

        form.setPreferredSize(new Dimension(350, 270));

        main.add(form);

        return main;
    }

    private void dangNhap() {

        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            lblStatus.setText("Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        btnLogin.setEnabled(false);
        btnLogin.setText("Đang xử lý...");

        try {

            User user = userDAO.findActiveByUsername(username);

            if (user == null) {
                lblStatus.setText(
                        "Tài khoản không tồn tại hoặc đã bị khóa!"
                );
                return;
            }

            if (BCrypt.checkpw(password, user.getPasswordHash())) {

                String roleText;

                if ("MANAGER".equals(user.getRole())) {
                    roleText = "Quản lý";
                } else {
                    roleText = "Nhân viên";
                }

                JOptionPane.showMessageDialog(
                        this,
                        "Đăng nhập thành công!\nXin chào " + user.getFullName(),
                        "Group 3 Cinema",
                        JOptionPane.INFORMATION_MESSAGE
                );

                new Dashboard(roleText, user.getId()).setVisible(true);
                dispose();

            } else {

                lblStatus.setText("Sai tài khoản hoặc mật khẩu!");
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Không thể kết nối hoặc đăng nhập!\n" + e.getMessage(),
                    "Lỗi đăng nhập",
                    JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();

        } finally {

            btnLogin.setEnabled(true);
            btnLogin.setText("Đăng nhập");
        }
    }
}
