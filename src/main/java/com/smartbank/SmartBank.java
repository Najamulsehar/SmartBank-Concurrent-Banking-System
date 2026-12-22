package com.smartbank;
import com.smartbank.ui.LoginFrame;import com.smartbank.ui.Theme;import javax.swing.SwingUtilities;
public class SmartBank {
 public static void main(String[] args){Theme.apply();SwingUtilities.invokeLater(()->new LoginFrame().setVisible(true));}
}
