package ProjectIV;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/** Admin application shell with grouped navigation and a modern operations workspace. */
public class Dashboard extends JFrame {
    private final CardLayout cards=new CardLayout();
    private final JPanel content=new JPanel(cards);
    private final Map<String,Refreshable> pages=new HashMap<>();
    private final Map<String,JButton> navButtons=new HashMap<>();
    private final JLabel pageTitle=new JLabel("Operations Dashboard");
    private final JLabel connection=new JLabel("● Database ready");

    public Dashboard(){
        setTitle("BusGo - Administration");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280,780);
        setMinimumSize(new Dimension(1100,700));
        setLocationRelativeTo(null);

        JPanel side=new JPanel();
        side.setLayout(new BoxLayout(side,BoxLayout.Y_AXIS));
        side.setBackground(UI.PRIMARY);
        side.setBorder(new EmptyBorder(22,14,18,14));
        side.setPreferredSize(new Dimension(225,0));

        JLabel logo=new JLabel("<html><span style='font-size:24px'>🚌</span> <b>BUSGO</b></html>");
        logo.setForeground(Color.WHITE); logo.setFont(UI.TITLE);
        JLabel tag=new JLabel("Administration Console"); tag.setForeground(new Color(0x9FB6CE)); tag.setFont(UI.SMALL);
        side.add(logo); side.add(Box.createVerticalStrut(4)); side.add(tag); side.add(Box.createVerticalStrut(26));

        addNav(side,"Dashboard","⌂",new ReportsPanel());
        addNav(side,"Buses","▣",new BusManagement());
        addNav(side,"Routes & Stops","⌁",new RouteManagement());
        addNav(side,"Schedules","◷",new ScheduleManagement());
        addNav(side,"Seat Availability","▦",new SeatManagement());
        addNav(side,"Fares","₹",new FareManagement());
        addNav(side,"Bookings","✓",new BookingManagement());
        addNav(side,"Users","◉",new UserManagement());

        side.add(Box.createVerticalGlue());
        JLabel admin=new JLabel("<html><span style='color:#9FB6CE'>SIGNED IN AS</span><br><b>"+esc(Session.fullName)+"</b></html>");
        admin.setForeground(Color.WHITE); admin.setBorder(new EmptyBorder(4,10,10,10)); admin.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(admin);

        JButton pw=UI.navButton("⚙","Change Password"), out=UI.navButton("↪","Logout");
        for(JButton b:new JButton[]{pw,out}){b.setAlignmentX(Component.LEFT_ALIGNMENT);b.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));}
        pw.addActionListener(e->PasswordDialog.change(this,true,Session.userId));
        out.addActionListener(e->{Session.clear();dispose();new LoginUI().setVisible(true);});
        side.add(pw); side.add(Box.createVerticalStrut(4)); side.add(out);

        content.setBackground(UI.BG);
        JPanel top=new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setBorder(new CompoundBorder(new MatteBorder(0,0,1,0,UI.BORDER),new EmptyBorder(13,20,13,20)));
        pageTitle.setFont(UI.BOLD.deriveFont(19f)); pageTitle.setForeground(UI.PRIMARY);
        connection.setForeground(UI.OK); connection.setFont(UI.SMALL.deriveFont(Font.BOLD));
        top.add(pageTitle,BorderLayout.WEST); top.add(connection,BorderLayout.EAST);

        JPanel main=new JPanel(new BorderLayout()); main.setBackground(UI.BG);
        main.add(top,BorderLayout.NORTH); main.add(content,BorderLayout.CENTER);

        add(side,BorderLayout.WEST); add(main,BorderLayout.CENTER);
        show("Dashboard");
    }

    private void addNav(JPanel side,String title,String icon,JPanel panel){
        content.add(panel,title);
        if(panel instanceof Refreshable r) pages.put(title,r);
        JButton b=UI.navButton(icon,title);
        b.setAlignmentX(Component.LEFT_ALIGNMENT); b.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        b.addActionListener(e->show(title));
        navButtons.put(title,b);
        side.add(b); side.add(Box.createVerticalStrut(4));
    }

    private void show(String title){
        cards.show(content,title);
        pageTitle.setText(title);
        for(Map.Entry<String,JButton> e:navButtons.entrySet()){
            boolean active=e.getKey().equals(title);
            e.getValue().setBackground(active?UI.PRIMARY_2:UI.PRIMARY);
            e.getValue().setForeground(active?Color.WHITE:new Color(0xDCE8F5));
        }
        Refreshable r=pages.get(title); if(r!=null) r.refresh();
    }

    private static String esc(String s){return s==null?"":s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");}
}
