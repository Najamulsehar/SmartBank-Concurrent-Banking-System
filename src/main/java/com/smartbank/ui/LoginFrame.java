package com.smartbank.ui;

import com.smartbank.controller.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final AuthController auth=new AuthController();
    private final JTextField username=Theme.field();
    private final JPasswordField password=Theme.passwordField();
    private final JLabel feedback=new JLabel(" ");
    public LoginFrame(){
        super("SmartBank | Secure Banking");setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1080,700);setMinimumSize(new Dimension(900,620));setLocationRelativeTo(null);
        JPanel root=new JPanel(new GridLayout(1,2));root.setBackground(Theme.SURFACE);
        JPanel brand=new JPanel(new GridBagLayout());brand.setBackground(Theme.NAVY);brand.setBorder(new EmptyBorder(35,35,35,35));
        JPanel identity=new JPanel();identity.setOpaque(false);identity.setLayout(new BoxLayout(identity,BoxLayout.Y_AXIS));
        JLabel mark=new JLabel("SB");mark.setOpaque(true);mark.setBackground(new Color(0,119,112));mark.setForeground(Color.WHITE);mark.setFont(new Font("Segoe UI",Font.BOLD,26));mark.setHorizontalAlignment(SwingConstants.CENTER);mark.setPreferredSize(new Dimension(62,62));mark.setMaximumSize(new Dimension(62,62));mark.setBorder(new EmptyBorder(12,15,12,15));mark.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel logo=new JLabel("SMARTBANK");logo.setForeground(Color.WHITE);logo.setFont(new Font("Segoe UI",Font.BOLD,34));logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel tagline=new JLabel("Banking, made dependable.");tagline.setForeground(new Color(211,223,236));tagline.setFont(new Font("Segoe UI",Font.PLAIN,17));tagline.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel promise=new JLabel("SECURE  •  SIMPLE  •  RELIABLE");promise.setForeground(new Color(135,207,198));promise.setFont(new Font("Segoe UI",Font.BOLD,11));promise.setAlignmentX(Component.CENTER_ALIGNMENT);
        identity.add(mark);identity.add(Box.createVerticalStrut(24));identity.add(logo);identity.add(Box.createVerticalStrut(10));identity.add(tagline);identity.add(Box.createVerticalStrut(34));identity.add(promise);brand.add(identity);

        JPanel right=new JPanel(new GridBagLayout());right.setBackground(Theme.SURFACE);right.setBorder(new EmptyBorder(35,55,35,55));
        JPanel form=new JPanel();form.setOpaque(false);form.setLayout(new BoxLayout(form,BoxLayout.Y_AXIS));form.setMaximumSize(new Dimension(560,480));
        JLabel title=Theme.heading("Welcome back");JLabel intro=new JLabel("Sign in to your SmartBank account");intro.setForeground(Theme.MUTED);intro.setFont(new Font("Segoe UI",Font.PLAIN,15));
        title.setAlignmentX(LEFT_ALIGNMENT);intro.setAlignmentX(LEFT_ALIGNMENT);form.add(title);form.add(Box.createVerticalStrut(8));form.add(intro);form.add(Box.createVerticalStrut(35));
        form.add(Theme.fieldLabel("USERNAME"));form.add(Box.createVerticalStrut(8));username.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));form.add(username);form.add(Box.createVerticalStrut(21));
        form.add(Theme.fieldLabel("PASSWORD"));form.add(Box.createVerticalStrut(8));
        JPanel passRow=new JPanel(new BorderLayout(8,0));passRow.setOpaque(false);passRow.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));passRow.add(password,BorderLayout.CENTER);
        JButton reveal=Theme.outlineButton("Show");reveal.setMargin(new Insets(5,12,5,12));reveal.addActionListener(e->{boolean show=password.getEchoChar()!=0;password.setEchoChar(show?(char)0:'•');reveal.setText(show?"Hide":"Show");});passRow.add(reveal,BorderLayout.EAST);form.add(passRow);
        JCheckBox remember=new JCheckBox("Show password");remember.setOpaque(false);remember.setForeground(Theme.MUTED);remember.setFont(new Font("Segoe UI",Font.PLAIN,12));remember.setAlignmentX(LEFT_ALIGNMENT);remember.addActionListener(e->{password.setEchoChar(remember.isSelected()?(char)0:'•');reveal.setText(remember.isSelected()?"Hide":"Show");});form.add(Box.createVerticalStrut(8));form.add(remember);
        form.add(Box.createVerticalStrut(10));feedback.setFont(new Font("Segoe UI",Font.PLAIN,12));feedback.setForeground(Theme.RED);feedback.setAlignmentX(LEFT_ALIGNMENT);form.add(feedback);form.add(Box.createVerticalStrut(12));
        JButton login=Theme.button("Sign in securely");login.setAlignmentX(LEFT_ALIGNMENT);login.setPreferredSize(new Dimension(190,46));login.setMaximumSize(new Dimension(220,46));login.addActionListener(e->doLogin());form.add(login);form.add(Box.createVerticalStrut(22));
        JButton register=Theme.outlineButton("Create a customer account");register.setAlignmentX(LEFT_ALIGNMENT);register.addActionListener(e->new RegistrationFrame(this,auth).setVisible(true));form.add(register);
        right.add(form);root.add(brand);root.add(right);setContentPane(root);getRootPane().setDefaultButton(login);
    }
    private void doLogin(){String u=username.getText().trim(),p=new String(password.getPassword());if(u.isBlank()||p.isBlank()){feedback.setText("Please enter both your username and password.");return;}try{Session s=auth.login(u,p);if(s==null){feedback.setText("Invalid credentials or inactive account. Please try again.");return;}dispose();if(s.isAdmin())new AdminDashboard(s).setVisible(true);else new CustomerDashboard(s).setVisible(true);}catch(Exception ex){feedback.setText("Unable to sign in: "+ex.getMessage());}}
}
