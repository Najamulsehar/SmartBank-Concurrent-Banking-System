package com.smartbank.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.JTableHeader;

/** Shared accessible visual system for SmartBank desktop screens. */
public final class Theme {
    private Theme() {}
    public static final Color NAVY=new Color(18,34,58), NAVY_LIGHT=new Color(31,52,79);
    public static final Color TEAL=new Color(0,119,112), TEAL_DARK=new Color(0,91,87), MINT=new Color(218,241,237);
    public static final Color BG=new Color(244,247,250), SURFACE=Color.WHITE, TEXT=new Color(31,43,58);
    public static final Color MUTED=new Color(105,119,135), BORDER=new Color(218,226,234);
    public static final Color RED=new Color(176,55,60), GREEN=new Color(35,125,88);
    public static final Font BODY=new Font("Segoe UI",Font.PLAIN,14), LABEL=new Font("Segoe UI",Font.BOLD,12);

    public static void apply(){
        try{UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());}catch(Exception ignored){}
        UIManager.put("Panel.background",BG); UIManager.put("Label.foreground",TEXT);
        UIManager.put("TabbedPane.font",new Font("Segoe UI",Font.BOLD,13));
        UIManager.put("TabbedPane.background",BG); UIManager.put("TabbedPane.selected",SURFACE);
        UIManager.put("Table.selectionBackground",MINT);UIManager.put("Table.selectionForeground",TEXT);
        UIManager.put("OptionPane.messageFont",BODY);UIManager.put("OptionPane.buttonFont",LABEL);
    }
    public static JPanel page(){JPanel p=new JPanel(new BorderLayout(20,20));p.setBackground(BG);p.setBorder(new EmptyBorder(26,30,26,30));return p;}
    public static JLabel heading(String s){JLabel l=new JLabel(s);l.setFont(new Font("Segoe UI",Font.BOLD,26));l.setForeground(TEXT);return l;}
    public static JLabel subheading(String s){JLabel l=new JLabel(s);l.setFont(new Font("Segoe UI",Font.BOLD,16));l.setForeground(TEXT);return l;}
    public static JLabel fieldLabel(String s){JLabel l=new JLabel(s);l.setFont(LABEL);l.setForeground(TEXT);return l;}
    public static JButton button(String s){return makeButton(s,TEAL,TEAL_DARK,SURFACE);}
    public static JButton secondaryButton(String s){return makeButton(s,NAVY_LIGHT,NAVY,SURFACE);}
    public static JButton outlineButton(String s){return makeButton(s,SURFACE,BORDER,TEAL_DARK);}
    private static JButton makeButton(String s,Color bg,Color border,Color fg){
        JButton b=new JButton(s);b.setUI(new BasicButtonUI());b.setFont(new Font("Segoe UI",Font.BOLD,13));b.setForeground(fg);b.setBackground(bg);b.setOpaque(true);b.setContentAreaFilled(true);b.setBorder(new CompoundBorder(new LineBorder(border,1,true),new EmptyBorder(10,17,10,17)));b.setFocusPainted(false);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));b.setRolloverEnabled(true);
        Color hover=bg.equals(TEAL)?new Color(0,101,96):bg.equals(NAVY_LIGHT)?new Color(42,67,98):new Color(239,247,247);
        b.getModel().addChangeListener(e->{ButtonModel m=b.getModel();if(m.isPressed()&&m.isArmed()){b.setBackground(bg.equals(TEAL)?new Color(0,78,74):NAVY);}else if(m.isRollover()){b.setBackground(hover);}else{b.setBackground(bg);}});return b;
    }
    public static JTextField field(){JTextField f=new JTextField(18);f.setFont(BODY);f.setForeground(TEXT);f.setCaretColor(TEAL);f.setBackground(SURFACE);f.setBorder(new CompoundBorder(new LineBorder(BORDER,1,true),new EmptyBorder(8,11,8,11)));f.setPreferredSize(new Dimension(230,42));f.setMaximumSize(new Dimension(Integer.MAX_VALUE,42));return f;}
    public static JPasswordField passwordField(){JPasswordField f=new JPasswordField(18);f.setFont(BODY);f.setForeground(TEXT);f.setCaretColor(TEAL);f.setBackground(SURFACE);f.setBorder(new CompoundBorder(new LineBorder(BORDER,1,true),new EmptyBorder(8,11,8,11)));f.setPreferredSize(new Dimension(230,42));f.setMaximumSize(new Dimension(Integer.MAX_VALUE,42));return f;}
    public static JPanel card(){JPanel p=new JPanel();p.setBackground(SURFACE);p.setBorder(new CompoundBorder(new LineBorder(BORDER,1,true),new EmptyBorder(20,20,20,20)));return p;}
    public static JTable table(Object[] columns){JTable t=new JTable(new javax.swing.table.DefaultTableModel(columns,0){@Override public boolean isCellEditable(int r,int c){return false;}});t.setFont(BODY);t.setRowHeight(32);t.setGridColor(BORDER);t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);t.setFillsViewportHeight(true);JTableHeader h=t.getTableHeader();h.setFont(LABEL);h.setBackground(NAVY);h.setForeground(SURFACE);h.setPreferredSize(new Dimension(h.getPreferredSize().width,38));return t;}
}
