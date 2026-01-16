package ui.frames;

import dao.KullaniciDAO;
import model.Kullanici;
import ui.components.StyleHelper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class KayitEkrani extends JFrame {
    private JTextField txtAd, txtSoyad, txtEmail, txtTc, txtTel;
    private JPasswordField txtSifre;
    private JComboBox<String> cmbRol;
    private KullaniciDAO kullaniciDAO;

    public KayitEkrani() {
        kullaniciDAO = new KullaniciDAO();
        setTitle("Etkinlik Takip Sistemi - Kayıt Ol");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));

        // Sol Panel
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

        // Sağ Panel
        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setLayout(new GridBagLayout());
        rightPanel.setBorder(new EmptyBorder(20, 50, 20, 50));

        GridBagConstraints gbcForm = new GridBagConstraints();
        gbcForm.fill = GridBagConstraints.HORIZONTAL;
        gbcForm.insets = new Insets(5, 0, 5, 0);
        gbcForm.gridx = 0; gbcForm.gridy = 0;

        JLabel lblBaslik = new JLabel("Hesap Oluştur");
        lblBaslik.setFont(StyleHelper.FONT_TITLE);
        lblBaslik.setForeground(StyleHelper.PRIMARY_COLOR);
        rightPanel.add(lblBaslik, gbcForm);

        gbcForm.gridy++;
        rightPanel.add(new JLabel("AD"), gbcForm);
        gbcForm.gridy++;
        txtAd = new JTextField(20);
        StyleHelper.styleTextField(txtAd);
        rightPanel.add(txtAd, gbcForm);

        gbcForm.gridy++;
        rightPanel.add(new JLabel("SOYAD"), gbcForm);
        gbcForm.gridy++;
        txtSoyad = new JTextField(20);
        StyleHelper.styleTextField(txtSoyad);
        rightPanel.add(txtSoyad, gbcForm);

        gbcForm.gridy++;
        rightPanel.add(new JLabel("E-POSTA"), gbcForm);
        gbcForm.gridy++;
        txtEmail = new JTextField(20);
        StyleHelper.styleTextField(txtEmail);
        rightPanel.add(txtEmail, gbcForm);

        gbcForm.gridy++;
        rightPanel.add(new JLabel("TC KİMLİK"), gbcForm);
        gbcForm.gridy++;
        txtTc = new JTextField(11);
        StyleHelper.styleTextField(txtTc);
        rightPanel.add(txtTc, gbcForm);

        gbcForm.gridy++;
        rightPanel.add(new JLabel("TELEFON"), gbcForm);
        gbcForm.gridy++;
        txtTel = new JTextField(15);
        StyleHelper.styleTextField(txtTel);
        rightPanel.add(txtTel, gbcForm);

        gbcForm.gridy++;
        rightPanel.add(new JLabel("ŞİFRE"), gbcForm);
        gbcForm.gridy++;
        txtSifre = new JPasswordField(20);
        StyleHelper.styleTextField(txtSifre);
        rightPanel.add(txtSifre, gbcForm);

        gbcForm.gridy++;
        rightPanel.add(new JLabel("HESAP TÜRÜ"), gbcForm);
        gbcForm.gridy++;
        cmbRol = new JComboBox<>(new String[]{"USER", "ADMIN"});
        cmbRol.setFont(StyleHelper.FONT_NORMAL);
        cmbRol.setBackground(Color.WHITE);
        rightPanel.add(cmbRol, gbcForm);

        gbcForm.gridy++;
        JButton btnKayit = new JButton("KAYDI TAMAMLA");
        StyleHelper.styleButton(btnKayit, new Color(46, 204, 113));
        btnKayit.addActionListener(e -> kayitOl());
        rightPanel.add(btnKayit, gbcForm);

        gbcForm.gridy++;
        JButton btnGiris = new JButton("Zaten hesabınız var mı? Giriş Yapın");
        btnGiris.setBorderPainted(false);
        btnGiris.setContentAreaFilled(false);
        btnGiris.setForeground(StyleHelper.PRIMARY_COLOR);
        btnGiris.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGiris.addActionListener(e -> {
            new GirisEkrani().setVisible(true);
            this.dispose();
        });
        rightPanel.add(btnGiris, gbcForm);

        add(leftPanel);
        add(rightPanel);
    }

    private void kayitOl() {
        String ad = txtAd.getText();
        String soyad = txtSoyad.getText();
        String email = txtEmail.getText();
        String tc = txtTc.getText();
        String tel = txtTel.getText();
        String sifre = new String(txtSifre.getPassword());
        String rol = (String) cmbRol.getSelectedItem();

        if (ad.isEmpty() || soyad.isEmpty() || email.isEmpty() || tc.isEmpty() || sifre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lütfen gerekli alanları doldurun.");
            return;
        }

        Kullanici k = new Kullanici(0, ad, soyad, tc, email, tel, sifre, rol);
        if (kullaniciDAO.kayitOl(k)) {
            JOptionPane.showMessageDialog(this, "Kayıt başarılı! Giriş yapabilirsiniz.");
            new GirisEkrani().setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Kayıt başarısız. TC veya Email kullanılıyor olabilir.");
        }
    }
}
