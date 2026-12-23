package ProjectIV;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.function.IntConsumer;

/** Reusable 2+2 bus seat map with clear visual states. */
final class SeatGrid extends JPanel {
    enum State { FREE, SELECTED, BOOKED, BLOCKED }
    private final JButton[] btn;

    SeatGrid(int total,IntConsumer onClick){
        setLayout(new GridLayout(0,5,8,8)); setOpaque(false);
        btn=new JButton[total+1];
        for(int i=1;i<=total;i++){
            if((i-1)%4==2)add(Box.createHorizontalStrut(18));
            JButton b=new JButton(String.valueOf(i));
            b.setPreferredSize(new Dimension(56,42)); b.setFont(UI.BOLD);
            b.setFocusPainted(false); b.setBorder(new LineBorder(Color.WHITE,1));
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            final int seat=i; b.addActionListener(e->onClick.accept(seat));
            btn[i]=b; add(b); setState(i,State.FREE,null);
        }
    }

    void setState(int seat,State state,String tip){
        JButton b=btn[seat]; if(b==null)return;
        Color c=switch(state){case FREE->UI.OK;case SELECTED->UI.ACCENT;case BOOKED->UI.GRAY;case BLOCKED->UI.DANGER;};
        b.setBackground(c); b.setForeground(Color.WHITE); b.setToolTipText(tip);
        b.setEnabled(true);
    }

    static JPanel legend(String... items){
        JPanel p=new JPanel(new FlowLayout(FlowLayout.CENTER,16,6)); p.setOpaque(false);
        for(String item:items){
            Color c=switch(item){case "Available"->UI.OK;case "Your selection"->UI.ACCENT;case "Taken"->UI.GRAY;default->UI.DANGER;};
            JLabel l=new JLabel("  "+item); l.setFont(UI.SMALL); l.setIcon(new ImageIcon(swatch(c))); p.add(l);
        }
        return p;
    }
    private static Image swatch(Color c){
        java.awt.image.BufferedImage im=new java.awt.image.BufferedImage(14,14,java.awt.image.BufferedImage.TYPE_INT_RGB);
        Graphics2D g=im.createGraphics();g.setColor(c);g.fillRoundRect(0,0,14,14,5,5);g.dispose();return im;
    }
}
