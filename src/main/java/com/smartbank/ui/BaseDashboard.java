package com.smartbank.ui;

import com.smartbank.controller.Session;
import javax.swing.*;
import java.awt.*;

public abstract class BaseDashboard extends JFrame {
    protected final Session session;
    protected final JPanel content = new JPanel(new BorderLayout());
    protected BaseDashboard(Session s,String title) {
        super(title); session=s; setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280,820); setMinimumSize(new Dimension(1050,680)); setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG);
    }
    protected abstract JComponent buildContent();
    protected void shell(String role) {
        JPanel root=new JPanel(new BorderLayout());root.setBackground(Theme.BG);
        JPanel top=new JPanel(new BorderLayout(20,0));top.setBackground(Theme.NAVY);top.setBorder(BorderFactory.createEmptyBorder(17,28,17,28));
        JPanel brandPanel=new JPanel();brandPanel.setOpaque(false);brandPanel.setLayout(new BoxLayout(brandPanel,BoxLayout.Y_AXIS));
        JLabel brand=new JLabel("SMARTBANK");brand.setForeground(Color.WHITE);brand.setFont(new Font("Segoe UI",Font.BOLD,21));
        JLabel tagline=new JLabel(role+"  •  Secure banking workspace");tagline.setForeground(new Color(202,215,229));tagline.setFont(new Font("Segoe UI",Font.PLAIN,11));brandPanel.add(brand);brandPanel.add(Box.createVerticalStrut(3));brandPanel.add(tagline);
        JButton logout=Theme.secondaryButton("Sign out");logout.addActionListener(e->{dispose();new LoginFrame().setVisible(true);});
        top.add(brandPanel,BorderLayout.WEST);top.add(logout,BorderLayout.EAST);
        root.add(top,BorderLayout.NORTH);content.setOpaque(false);root.add(content,BorderLayout.CENTER);setContentPane(root);
        content.add(buildContent(),BorderLayout.CENTER);
    }
}
