package ui.frames;

import dao.KullaniciDAO;
import model.Kullanici;
import ui.components.StyleHelper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class GirisEkrani extends JFrame {
    private JTextField txtEmail;
    private JPasswordField txtSifre;
    private KullaniciDAO kullaniciDAO;

    public GirisEkrani() {
        kullaniciDAO = new KullaniciDAO();
        setTitle("Etkinlik Takip Sistemi - Giriş");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));

        // Sol Panel (Mavi Alan)
        JPanel leftPanel = new JPanel();
        leftPanel.setBackground(StyleHelper.PRIMARY_COLOR);
        leftPanel.setLayout(new GridBagLayout());
        
        JLabel lblLogo = new JLabel("Etkinlik");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 48));
        lblLogo.setForeground(Color.WHITE);
        
        JLabel lblSub = new JLabel("Takip Sistemi");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        lblSub.setForeground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        leftPanel.add(lblLogo, gbc);
        gbc.gridy = 1;
        leftPanel.add(lblSub, gbc);

        // Sağ Panel (Form Alanı)
        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setLayout(new GridBagLayout());
        rightPanel.setBorder(new EmptyBorder(50, 50, 50, 50));

        GridBagConstraints gbcForm = new GridBagConstraints();
        gbcForm.fill = GridBagConstraints.HORIZONTAL;
        gbcForm.insets = new Insets(10, 0, 10, 0);
        gbcForm.gridx = 0; gbcForm.gridy = 0;

        JLabel lblGirisYap = new JLabel("Giriş Yap");
        lblGirisYap.setFont(StyleHelper.FONT_TITLE);
        lblGirisYap.setForeground(StyleHelper.PRIMARY_COLOR);
        rightPanel.add(lblGirisYap, gbcForm);

        gbcForm.gridy++;
        JLabel lblEmail = new JLabel("E-POSTA");
        lblEmail.setFont(StyleHelper.FONT_BOLD);
        rightPanel.add(lblEmail, gbcForm);

        gbcForm.gridy++;
        txtEmail = new JTextField(20);
        StyleHelper.styleTextField(txtEmail);
        rightPanel.add(txtEmail, gbcForm);

        gbcForm.gridy++;
        JLabel lblSifre = new JLabel("ŞİFRE");
        lblSifre.setFont(StyleHelper.FONT_BOLD);
        rightPanel.add(lblSifre, gbcForm);

        gbcForm.gridy++;
        txtSifre = new JPasswordField(20);
        StyleHelper.styleTextField(txtSifre);
        rightPanel.add(txtSifre, gbcForm);

        gbcForm.gridy++;
        JButton btnGiris = new JButton("GİRİŞ YAP");
        StyleHelper.styleButton(btnGiris, StyleHelper.PRIMARY_COLOR);
        btnGiris.addActionListener(e -> girisYap());
        rightPanel.add(btnGiris, gbcForm);

        gbcForm.gridy++;
        JButton btnKayit = new JButton("Hesabınız yok mu? Kayıt Olun");
        btnKayit.setBorderPainted(false);
        btnKayit.setContentAreaFilled(false);
        btnKayit.setForeground(StyleHelper.PRIMARY_COLOR);
        btnKayit.setFont(StyleHelper.FONT_NORMAL);
        btnKayit.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnKayit.addActionListener(e -> {
            new KayitEkrani().setVisible(true);
            this.dispose();
        });
        rightPanel.add(btnKayit, gbcForm);

        add(leftPanel);
        add(rightPanel);
    }

    private void girisYap() {
        String email = txtEmail.getText();
        String sifre = new String(txtSifre.getPassword());

        if (email.isEmpty() || sifre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lütfen tüm alanları doldurun.");
            return;
        }

        Kullanici kullanici = kullaniciDAO.girisYap(email, sifre);
        if (kullanici != null) {
            if ("ADMIN".equals(kullanici.getRol())) {
                new AdminEkrani(kullanici).setVisible(true);
            } else {
                new AnaSayfa(kullanici).setVisible(true);
            }
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Hatalı e-posta veya şifre.");
        }
    }
}
