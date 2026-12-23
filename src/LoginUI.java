package ProjectIV;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

/** Modern entry screen for passenger and administrator accounts. */
public class LoginUI extends JFrame {
    private final JTextField username=UI.field(20);
    private final JPasswordField password=UI.passwordField(20);
    private final JComboBox<String> role=new JComboBox<>(new String[]{"Passenger","Admin"});
    private int failures=0; private long lockedUntil=0;

    public LoginUI(){
        setTitle("BusGo - Sign in");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900,570); setResizable(false); setLocationRelativeTo(null);

        JPanel left=new JPanel(new BorderLayout());
        left.setBackground(UI.PRIMARY);
        left.setBorder(new EmptyBorder(35,38,35,38));
        JLabel brand=new JLabel("<html><span style='font-size:38px'>🚌</span><br><font size='6'><b>BUSGO</b></font></html>");
        brand.setForeground(Color.WHITE);
        JLabel tagline=new JLabel("<html><font color='#BFD2E4' size='4'>A smarter way to book your<br>next bus journey.</font><br><br>"
                +"<font color='#8FAAC2'>✓ Choose your exact boarding stop<br>✓ Visual seat selection<br>✓ Instant digital ticket</font></html>");
        left.add(brand,BorderLayout.NORTH); left.add(tagline,BorderLayout.CENTER);
        JLabel footer=new JLabel("Bus Reservation System • Java + MySQL");
        footer.setForeground(new Color(0x8FAAC2)); footer.setFont(UI.SMALL); left.add(footer,BorderLayout.SOUTH);

        JPanel right=new JPanel(new GridBagLayout()); right.setBackground(UI.BG);
        JPanel box=UI.roundPanel(Color.WHITE,22); box.setLayout(new BorderLayout(0,18));
        box.setBorder(new CompoundBorder(new LineBorder(UI.BORDER),new EmptyBorder(28,32,28,32)));
        box.setPreferredSize(new Dimension(430,440));

        JPanel head=new JPanel(new BorderLayout(0,5)); head.setOpaque(false);
        JLabel h=new JLabel("Welcome back"); h.setFont(UI.TITLE); h.setForeground(UI.PRIMARY);
        JLabel s=new JLabel("Sign in to continue your journey"); s.setForeground(UI.MUTED);
        head.add(h,BorderLayout.NORTH); head.add(s,BorderLayout.CENTER);

        JPanel form=new JPanel(new GridBagLayout()); form.setOpaque(false);
        GridBagConstraints g=new GridBagConstraints(); g.insets=new Insets(7,0,7,0); g.fill=GridBagConstraints.HORIZONTAL; g.weightx=1; g.gridx=0;
        g.gridy=0; form.add(label("Account type"),g); g.gridy=1; form.add(role,g);
        g.gridy=2; form.add(label("Username"),g); g.gridy=3; form.add(username,g);
        g.gridy=4; form.add(label("Password"),g); g.gridy=5; form.add(password,g);

        JButton login=UI.button("Sign in  →",UI.ACCENT); login.setPreferredSize(new Dimension(0,42));
        JButton register=UI.outlineButton("Create passenger account");
        login.addActionListener(e->UI.safe(this,this::loginUser));
        register.addActionListener(e->new RegisterUI(this).setVisible(true));
        JPanel actions=new JPanel(new GridLayout(2,1,0,8)); actions.setOpaque(false);
        actions.add(login); actions.add(register);

        JPanel content=new JPanel(new BorderLayout(0,10)); content.setOpaque(false);
        content.add(form,BorderLayout.CENTER); content.add(actions,BorderLayout.SOUTH);
        box.add(head,BorderLayout.NORTH); box.add(content,BorderLayout.CENTER);
        right.add(box);

        add(left,BorderLayout.WEST); add(right,BorderLayout.CENTER);
        left.setPreferredSize(new Dimension(350,0));
        getRootPane().setDefaultButton(login);
    }

    private JLabel label(String text){ JLabel l=new JLabel(text); l.setFont(UI.BOLD); l.setForeground(UI.TEXT); return l; }

    private void loginUser() throws Exception{
        long now=System.currentTimeMillis();
        if(now<lockedUntil) throw new IllegalStateException("Too many failed attempts. Try again in "+((lockedUntil-now)/1000+1)+" seconds.");
        String u=username.getText().trim(), p=new String(password.getPassword());
        if(u.isEmpty()||p.isEmpty()) throw new IllegalArgumentException("Please enter username and password.");
        boolean admin=role.getSelectedIndex()==1;
        List<Object[]> rs=Db.rows(admin
                ?"SELECT admin_id,password_hash,full_name,'Active' FROM admin WHERE username=?"
                :"SELECT user_id,password_hash,full_name,status FROM users WHERE username=?",u);
        if(rs.isEmpty()||!PasswordUtil.verify(p,Db.s(rs.get(0)[1]))){
            if(++failures>=5){lockedUntil=now+30_000;failures=0;}
            throw new IllegalArgumentException("Invalid username or password.");
        }
        Object[] row=rs.get(0);
        if("Blocked".equals(Db.s(row[3]))) throw new IllegalStateException("Your account has been blocked. Please contact the administrator.");
        failures=0; Session.set(Db.i(row[0]),Db.s(row[2]),admin); dispose();
        (admin?new Dashboard():new PassengerDashboard()).setVisible(true);
    }

    public static void main(String[] args){
        SwingUtilities.invokeLater(()->{UI.init();UI.safe(null,DBConnection::ensureDefaultAdmin);new LoginUI().setVisible(true);});
    }
}
