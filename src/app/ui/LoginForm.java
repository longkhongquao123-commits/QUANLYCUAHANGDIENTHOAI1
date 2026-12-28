/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app.ui;

/**
 *
 * @author ASUS
 */


import app.dao.TaiKhoanDAO;
import app.model.NhanVien;
import java.awt.*;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.*;

public class LoginForm extends JFrame {
    private final JTextField txtUser = new JTextField(16);
    private final JPasswordField pwdPass = new JPasswordField(16);
    private final JLabel lblTB = new JLabel(" ");
    private final JButton btnDN = new JButton("Đăng nhập");
    private final TaiKhoanDAO dao = new TaiKhoanDAO();
    private int soLanSai = 0;

    public LoginForm() {
        super("Đăng nhập – Cửa hàng điện thoại Huy Linh");

        JPanel form = new JPanel(new GridLayout(2, 2, 6, 8));
        form.add(new JLabel("Tên đăng nhập:")); form.add(txtUser);
        form.add(new JLabel("Mật khẩu:"));      form.add(pwdPass);

        btnDN.addActionListener(e -> dangNhap());
        getRootPane().setDefaultButton(btnDN); // Enter = Đăng nhập
        lblTB.setForeground(Color.RED);

        JPanel duoi = new JPanel(new BorderLayout(0, 6));
        duoi.add(lblTB, BorderLayout.NORTH);
        duoi.add(btnDN, BorderLayout.SOUTH);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        root.add(form, BorderLayout.CENTER);
        root.add(duoi, BorderLayout.SOUTH);

        setContentPane(root);
        pack();
        setResizable(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void dangNhap() {
        String user = txtUser.getText().trim();
        char[] pass = pwdPass.getPassword();
        if (user.isEmpty() || pass.length == 0) {
            lblTB.setText("Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu!");
            Arrays.fill(pass, '0');
            return;
        }
        try {
            NhanVien nv = dao.dangNhap(user, pass);
            if (nv == null) {
                if (++soLanSai >= 3) {
                    lblTB.setText("Sai 3 lần, tạm khóa nút đăng nhập!");
                    btnDN.setEnabled(false);
                } else {
                    lblTB.setText("Sai tên đăng nhập hoặc mật khẩu (" + soLanSai + "/3)!");
                    pwdPass.setText("");
                }
                return;
            }
            if (!"Đang làm".equals(nv.getTrangThai())) {
                lblTB.setText("Tài khoản đã bị khóa hoặc ngừng hoạt động!");
                pwdPass.setText("");
                return;
            }
            dispose();
            new MainFrame(nv).setVisible(true);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Không kết nối được CSDL:\n"
                    + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(pass, '0'); // xóa mật khẩu khỏi bộ nhớ
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
    

