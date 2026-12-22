package com.smartbank.ui;

import com.smartbank.controller.*;
import com.smartbank.model.*;
import com.smartbank.service.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;

public class AdminDashboard extends BaseDashboard {
    private final AdminController controller;
    public AdminDashboard(Session s) { super(s,"SmartBank | Administration"); controller=new AdminController(s); shell("ADMINISTRATION"); }

    @Override protected JComponent buildContent() {
        JPanel page=Theme.page();
        JPanel heading=new JPanel(new BorderLayout(6,4)); heading.setOpaque(false);
        heading.add(Theme.heading("Administration & monitoring"),BorderLayout.NORTH);
        JLabel subtitle=new JLabel("Manage customer accounts, review activity and monitor banking operations."); subtitle.setForeground(Theme.MUTED); heading.add(subtitle,BorderLayout.SOUTH);
        page.add(heading,BorderLayout.NORTH);
        JTabbedPane tabs=new JTabbedPane(); tabs.setFont(new Font("Segoe UI",Font.BOLD,13));
        tabs.addTab("Overview",overview()); tabs.addTab("All transactions",transactionTable(false));
        tabs.addTab("Failed attempts",failedAttempts()); tabs.addTab("Customers & accounts",customerAccounts());
        tabs.addTab("Reports & audit",reports());
        page.add(tabs,BorderLayout.CENTER); return page;
    }

    private JPanel overview() {
        JPanel p=new JPanel(new BorderLayout(14,14));p.setOpaque(false);
        JPanel cards=new JPanel(new GridLayout(2,3,14,14));cards.setOpaque(false);
        try { TransactionMonitoringService.TransactionSummary s=controller.summary();
            cards.add(metric("Total transactions",s.totalTransactions(),"Recorded financial ledger entries"));
            cards.add(metric("Successful",s.successfulTransactions(),"Completed financial operations"));
            cards.add(metric("Failed",s.failedTransactions(),"Failed ledger entries"));
            cards.add(metric("Pending",s.pendingTransactions(),"Awaiting processing"));
            cards.add(metric("Successful volume", "PKR "+money(s.successfulAmount()),"Gross successful transaction amount"));
            int rejected=0; try { rejected=controller.failedAttempts().size(); } catch(Exception migrationMissing) { /* Migration is documented in database/05_failed_transaction_logging.sql. */ }
            cards.add(metric("Rejected attempts",rejected,"Separate failure log; no balance impact"));
        } catch(Exception ex) { cards.add(metric("Dashboard data unavailable",ex.getMessage(),"Check database connection and migration")); }
        p.add(cards,BorderLayout.CENTER);
        JButton refresh=Theme.button("Refresh dashboard");refresh.addActionListener(e->reload());JPanel bottom=new JPanel(new FlowLayout(FlowLayout.RIGHT));bottom.setOpaque(false);bottom.add(refresh);p.add(bottom,BorderLayout.SOUTH);return p;
    }
    private JPanel metric(String title,Object value,String note) {
        JPanel c=Theme.card();c.setLayout(new BoxLayout(c,BoxLayout.Y_AXIS));JLabel t=new JLabel(title);t.setForeground(Theme.MUTED);t.setFont(new Font("Segoe UI",Font.BOLD,13));
        JLabel v=new JLabel(String.valueOf(value));v.setForeground(Theme.NAVY);v.setFont(new Font("Segoe UI",Font.BOLD,25));JLabel n=new JLabel(note);n.setForeground(Theme.MUTED);n.setFont(new Font("Segoe UI",Font.PLAIN,11));
        c.add(t);c.add(Box.createVerticalStrut(14));c.add(v);c.add(Box.createVerticalStrut(8));c.add(n);return c;
    }
    private JPanel transactionTable(boolean ignored) {
        JPanel p=Theme.card();p.setLayout(new BorderLayout(8,8));p.add(Theme.subheading("Financial transaction ledger"),BorderLayout.NORTH);
        JTable table=Theme.table(new Object[]{"ID","Reference","Type","Sender","Receiver","Amount (PKR)","Status","Created"});
        try { fillTransactions(table,controller.transactions()); } catch(Exception ex){showError(ex);} p.add(new JScrollPane(table),BorderLayout.CENTER);return p;
    }
    private JPanel failedAttempts() {
        JPanel p=Theme.card();p.setLayout(new BorderLayout(8,8));
        JLabel note=new JLabel("Rejected attempts are logged separately and never change account balances.");note.setForeground(Theme.MUTED);p.add(note,BorderLayout.NORTH);
        JTable t=Theme.table(new Object[]{"Attempt ID","Type","Sender account","Receiver account","Amount (PKR)","Reason","Attempted at"});
        try { DefaultTableModel m=(DefaultTableModel)t.getModel();for(AdminQueryService.FailureAttempt x:controller.failedAttempts())m.addRow(new Object[]{x.id(),x.type(),x.sender(),x.receiver(),x.amount(),x.reason(),x.attemptedAt()}); }
        catch(Exception ex){showError(ex);}p.add(new JScrollPane(t),BorderLayout.CENTER);return p;
    }
    private JPanel customerAccounts() {
        JPanel p=Theme.card();p.setLayout(new BorderLayout(10,12));
        JPanel top=new JPanel(new BorderLayout());top.setOpaque(false);top.add(Theme.subheading("Customer and account directory"),BorderLayout.WEST);
        JButton refresh=Theme.button("Refresh directory");top.add(refresh,BorderLayout.EAST);p.add(top,BorderLayout.NORTH);
        JTable t=Theme.table(new Object[]{"Customer ID","Customer name","Username","Email","Phone","Account ID","Account number","Type","Balance (PKR)","Status"});
        Runnable load=()->{try{DefaultTableModel m=(DefaultTableModel)t.getModel();m.setRowCount(0);for(AdminQueryService.CustomerAccountRow r:controller.customersAndAccounts())m.addRow(new Object[]{r.customerId(),r.fullName(),r.username(),r.email(),r.phone(),r.accountId()==0?"—":r.accountId(),r.accountNumber(),r.accountType(),r.balance(),r.accountStatus()==null?"NO ACCOUNT":r.accountStatus()});}catch(Exception ex){showError(ex);}};
        refresh.addActionListener(e->load.run());load.run();p.add(new JScrollPane(t),BorderLayout.CENTER);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));actions.setOpaque(false);JTextField id=Theme.field();id.setColumns(8);JButton activate=Theme.button("Activate selected ID"),deactivate=Theme.secondaryButton("Deactivate selected ID");
        actions.add(new JLabel("Account ID"));actions.add(id);actions.add(activate);actions.add(deactivate);
        activate.addActionListener(e->change(id,true,load));deactivate.addActionListener(e->change(id,false,load));p.add(actions,BorderLayout.SOUTH);return p;
    }
    private JPanel reports() {
        JPanel p=new JPanel(new BorderLayout(10,10));p.setOpaque(false);
        JPanel filters=Theme.card();filters.setLayout(new FlowLayout(FlowLayout.LEFT,10,8));
        JTextField from=Theme.field(),to=Theme.field(),txId=Theme.field();from.setColumns(10);to.setColumns(10);txId.setColumns(7);
        from.setText(LocalDate.now().minusDays(30).toString());to.setText(LocalDate.now().toString());
        JButton run=Theme.button("Run date-range report"),audit=Theme.secondaryButton("View transaction audit");
        filters.add(new JLabel("From (YYYY-MM-DD)"));filters.add(from);filters.add(new JLabel("To"));filters.add(to);filters.add(run);filters.add(new JLabel("Transaction ID"));filters.add(txId);filters.add(audit);
        p.add(filters,BorderLayout.NORTH);
        JTable table=Theme.table(new Object[]{"ID","Reference","Type","Sender","Receiver","Amount (PKR)","Status","Created"});p.add(new JScrollPane(table),BorderLayout.CENTER);
        JTextArea details=new JTextArea(5,40);details.setEditable(false);details.setFont(new Font("Segoe UI",Font.PLAIN,12));details.setBorder(BorderFactory.createTitledBorder("Audit events"));p.add(new JScrollPane(details),BorderLayout.SOUTH);
        run.addActionListener(e->{try{LocalDate start=LocalDate.parse(from.getText().trim()),end=LocalDate.parse(to.getText().trim());fillTransactions(table,controller.between(start.atStartOfDay(),end.plusDays(1).atStartOfDay().minusNanos(1)));}catch(Exception ex){showError(new IllegalArgumentException("Enter valid dates in YYYY-MM-DD format, with From not after To. "+ex.getMessage()));}});
        audit.addActionListener(e->{try{long id=Long.parseLong(txId.getText().trim());StringBuilder b=new StringBuilder();for(TransactionMonitoringService.AuditEntry a:controller.audit(id))b.append(a.createdAt()).append(" | ").append(a.eventType()).append(" | ").append(a.message()).append('\n');details.setText(b.length()==0?"No audit events found.":b.toString());}catch(Exception ex){showError(ex);}});
        return p;
    }
    private void fillTransactions(JTable table,List<BankTransaction> rows){DefaultTableModel m=(DefaultTableModel)table.getModel();m.setRowCount(0);for(BankTransaction x:rows)m.addRow(new Object[]{x.getTransactionId(),x.getTransactionReference(),x.getTransactionType(),x.getSenderAccountId(),x.getReceiverAccountId(),x.getAmount(),x.getStatus(),x.getCreatedAt()});}
    private void change(JTextField id,boolean active,Runnable reload){try{int n=Integer.parseInt(id.getText().trim());if(active)controller.activate(n);else controller.deactivate(n);JOptionPane.showMessageDialog(this,"Account status updated successfully.");reload.run();}catch(Exception ex){showError(ex);}}
    private void reload(){dispose();new AdminDashboard(session).setVisible(true);}
    private void showError(Exception e){JOptionPane.showMessageDialog(this,e.getMessage(),"Operation failed",JOptionPane.ERROR_MESSAGE);}
    private String money(BigDecimal n){return n==null?"0.00":n.setScale(2,java.math.RoundingMode.HALF_UP).toPlainString();}
}
