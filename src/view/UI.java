package view;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.JTableHeader;
import java.awt.*;

public final class UI {
    private UI() {}

    // ---- Palette ----
    public static final Color PRIMARY      = new Color(0x00897B);
    public static final Color PRIMARY_DARK = new Color(0x00695C);
    public static final Color ACCENT       = new Color(0xFB8C00);
    public static final Color BG           = new Color(0xF4F6F8);
    public static final Color CARD         = Color.WHITE;
    public static final Color TEXT         = new Color(0x263238);
    public static final Color MUTED        = new Color(0x78909C);
    public static final Color DANGER       = new Color(0xE53935);
    public static final Color SUCCESS      = new Color(0x2E7D32);
    public static final Color BORDER       = new Color(0xCFD8DC);

    // ---- Fonts ----
    public static final Font H1        = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font H2        = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font BODY      = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font SMALL     = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font MONO      = new Font("Consolas", Font.PLAIN, 13);

    // ---- Buttons ----
    public static JButton primary(String t) { 
    	return button(t, PRIMARY, Color.WHITE); 
	}
    public static JButton accent(String t)  { 
    	return button(t, ACCENT, Color.WHITE); 
	}
    public static JButton danger(String t)  { 
    	return button(t, DANGER, Color.WHITE); 
	}

    // Ghost button for secondary action
    public static JButton ghost(String t) {
        JButton b = button(t, CARD, PRIMARY);
        b.putClientProperty("ghost", Boolean.TRUE);
        return b;
    }

    public static JButton button(String text, Color bg, Color fg) {
        JButton b = new JButton(text) {
            @Override 
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = bg;
                if (getModel().isPressed())       
                	fill = bg.darker();
                else if (getModel().isRollover())  
                	fill = mix(bg, Color.WHITE, 0.12f);
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                if (Boolean.TRUE.equals(getClientProperty("ghost"))) {
                    g2.setColor(PRIMARY);
                    g2.setStroke(new BasicStroke(1.4f));
                    g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setForeground(fg);
        b.setFont(BODY_BOLD);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(9, 18, 9, 18));
        return b;
    }

    // ---- Labels ----
    public static JLabel h1(String t)    { 
    	return label(t, H1, TEXT); 
	}
    public static JLabel h2(String t)    { 
    	return label(t, H2, PRIMARY_DARK); 
	}
    public static JLabel body(String t)  { 
    	return label(t, BODY, TEXT); 
	}
    public static JLabel muted(String t) { 
    	return label(t, SMALL, MUTED); 
	}

    public static JLabel label(String t, Font f, Color c) {
        JLabel l = new JLabel(t);
        l.setFont(f);
        l.setForeground(c);
        return l;
    }

    // ---- Containers ----
    public static JPanel headerBar(String title, String subtitle) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(PRIMARY);
        p.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel t = new JLabel(title);
        t.setFont(H1);
        t.setForeground(Color.WHITE);
        p.add(t, BorderLayout.WEST);

        if (subtitle != null) {
            JLabel s = new JLabel(subtitle);
            s.setFont(BODY);
            s.setForeground(new Color(0xE0F2F1));
            s.setHorizontalAlignment(SwingConstants.RIGHT);
            p.add(s, BorderLayout.EAST);
        }
        return p;
    }

    public static JPanel card(String title) {
        JPanel p = new JPanel();
        p.setBackground(CARD);
        Border line = new LineBorder(BORDER, 1, true);
        p.setBorder(BorderFactory.createCompoundBorder(line, new EmptyBorder(12, 14, 12, 14)));
        if (title != null) {
            p.setLayout(new BorderLayout(0, 8));
            p.add(h2(title), BorderLayout.NORTH);
        }
        return p;
    }

    public static <T extends JComponent> T field(T c) {
        c.setFont(BODY);
        c.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(5, 8, 5, 8)));
        Dimension d = c.getPreferredSize();
        c.setPreferredSize(new Dimension(Math.max(d.width, 180), 30));
        return c;
    }

    public static JPanel formPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        return p;
    }

    public static void addRow(JPanel form, int row, String labelText, JComponent comp) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 4);
        g.gridx = 0; g.gridy = row;
        g.anchor = GridBagConstraints.WEST;
        JLabel l = label(labelText, BODY_BOLD, TEXT);
        form.add(l, g);

        g.gridx = 1; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL;
        form.add(field(comp), g);
    }

    // ---- Table ----
    public static void styleTable(JTable t) {
        t.setFont(BODY);
        t.setRowHeight(26);
        t.setGridColor(BORDER);
        t.setShowGrid(true);
        t.setSelectionBackground(new Color(0xB2DFDB));
        t.setSelectionForeground(TEXT);
        t.setFillsViewportHeight(true);
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        final Color headerBg = new Color(0xE3E8EB);
        javax.swing.table.DefaultTableCellRenderer hr = new javax.swing.table.DefaultTableCellRenderer();
        hr.setOpaque(true);
        hr.setBackground(headerBg);
        hr.setForeground(TEXT);
        hr.setFont(BODY_BOLD);
        hr.setHorizontalAlignment(SwingConstants.LEFT);
        hr.setBorder(new EmptyBorder(4, 6, 4, 6));
        h.setDefaultRenderer(hr);
    }

    public static void styleFrame(JFrame f) {
        f.getContentPane().setBackground(BG);
    }

    private static Color mix(Color a, Color b, float ratio) {
        return new Color(
            (int) (a.getRed()   * (1 - ratio) + b.getRed()   * ratio),
            (int) (a.getGreen() * (1 - ratio) + b.getGreen() * ratio),
            (int) (a.getBlue()  * (1 - ratio) + b.getBlue()  * ratio));
    }
}
