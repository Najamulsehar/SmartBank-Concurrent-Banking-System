package com.smartbank.ui;

import com.smartbank.controller.AuthController;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RegistrationFrame extends JFrame {
    public RegistrationFrame(JFrame parent,AuthController auth){
        super("Create SmartBank account");setDefaultCloseOperation(DISPOSE_ON_CLOSE);setSize(690,690);setMinimumSize(new Dimension(610,640));setLocationRelativeTo(parent);
        JPanel page=Theme.page();JPanel intro=new JPanel();intro.setOpaque(false);intro.setLayout(new BoxLayout(intro,BoxLayout.Y_AXIS));
        JLabel title=Theme.heading("Create your customer profile");JLabel note=new JLabel("A few details are needed to get your banking profile started.");note.setForeground(Theme.MUTED);note.setFont(Theme.BODY);intro.add(title);intro.add(Box.createVerticalStrut(6));intro.add(note);page.add(intro,BorderLayout.NORTH);
        JPanel form=Theme.card();form.setLayout(new GridBagLayout());GridBagConstraints c=new GridBagConstraints();c.insets=new Insets(10,12,10,12);c.fill=GridBagConstraints.HORIZONTAL;
        JTextField name=Theme.field(),user=Theme.field(),email=Theme.field(),phone=Theme.field(),address=Theme.field();JPasswordField pass=Theme.passwordField();
        String[] labels={"Full name","Username","Email address","Password","Phone (optional)","Address (optional)"};JComponent[] fields={name,user,email,pass,phone,address};
       for (int i = 0; i < labels.length; i++) {
    c.gridx = 0;
    c.gridy = i;
    c.weightx = 0;
    c.ipady = 12;
    form.add(Theme.fieldLabel(labels[i]), c);

    c.gridx = 1;
    c.weightx = 1;
    form.add(fields[i], c);

}
        JCheckBox show=new JCheckBox("Show password");show.setOpaque(false);show.setForeground(Theme.MUTED);show.addActionListener(e->pass.setEchoChar(show.isSelected()?(char)0:'•'));c.gridx=1;c.gridy=6;c.weightx=1;form.add(show,c);
        page.add(form,BorderLayout.CENTER);
        JButton submit=Theme.button("Create customer account");submit.addActionListener(e->{if(name.getText().isBlank()||user.getText().isBlank()||email.getText().isBlank()||pass.getPassword().length==0){JOptionPane.showMessageDialog(this,"Please complete the required fields: name, username, email and password.","Missing information",JOptionPane.WARNING_MESSAGE);return;}try{auth.register(user.getText().trim(),email.getText().trim(),new String(pass.getPassword()),name.getText().trim(),phone.getText().trim(),address.getText().trim());JOptionPane.showMessageDialog(this,"Registration successful. You can now sign in.","Account created",JOptionPane.INFORMATION_MESSAGE);dispose();}catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Registration failed",JOptionPane.ERROR_MESSAGE);}});
        JButton cancel=Theme.outlineButton("Cancel");cancel.addActionListener(e->dispose());JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));actions.setOpaque(false);actions.add(cancel);actions.add(submit);page.add(actions,BorderLayout.SOUTH);setContentPane(page);
    }
}
