package ui.components;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

public class StyleHelper {
    // Canlı ve Modern Renkler
    public static final Color PRIMARY_COLOR = new Color(52, 152, 219); // Peter River (Canlı Mavi)
    public static final Color SECONDARY_COLOR = new Color(230, 126, 34); // Carrot (Canlı Turuncu)
    public static final Color SUCCESS_COLOR = new Color(46, 204, 113); // Emerald (Canlı Yeşil)
    public static final Color DANGER_COLOR = new Color(231, 76, 60); // Alizarin (Canlı Kırmızı)
    public static final Color DARK_BG = new Color(44, 62, 80); // Midnight Blue
    public static final Color BACKGROUND_COLOR = new Color(236, 240, 241); // Clouds (Çok açık gri)
    public static final Color TEXT_COLOR = new Color(44, 62, 80);
    public static final Color WHITE = Color.WHITE;
    public static final Color INPUT_BORDER = new Color(189, 195, 199); // Silver

    // Fontlar
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 32); // Daha büyük başlık
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 15);

    public static void styleButton(JButton btn, Color bgColor) {
        btn.setBackground(bgColor);
        btn.setForeground(WHITE);
        btn.setFont(FONT_BUTTON);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false); // Kenarlığı kaldır
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        // İç boşluk ekle
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
    }
    
    public static void styleTextField(JTextField txt) {
        txt.setFont(FONT_NORMAL);
        txt.setForeground(TEXT_COLOR);
        txt.setBackground(WHITE);
        // Padding ve Kenarlık
        Border line = new LineBorder(INPUT_BORDER, 1);
        Border empty = new EmptyBorder(8, 10, 8, 10);
        txt.setBorder(new CompoundBorder(line, empty));
    }
}
