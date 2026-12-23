package ProjectIV;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Set;
import java.util.TreeSet;

/** Visual seat-selection flow with live fare total and journey timeline. */
final class SeatSelectionDialog extends JDialog {
    private final Trip trip;
    private final SeatGrid grid;
    private final Set<Integer> selected=new TreeSet<>();
    private Set<Integer> taken=new TreeSet<>();
    private final JLabel summary=new JLabel("Choose your seat(s)");

    SeatSelectionDialog(Window owner,Trip trip){
        super(owner,"Choose your seats",ModalityType.APPLICATION_MODAL);
        this.trip=trip;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel head=UI.roundPanel(UI.PRIMARY,18);
        head.setLayout(new BorderLayout(10,8)); head.setBorder(new EmptyBorder(16,18,16,18));
        JLabel title=new JLabel("<html><b>"+esc(trip.busName())+"</b>  <font color='#BFD2E4'>"+esc(trip.busType())+"</font></html>");
        title.setForeground(Color.WHITE); title.setFont(UI.BOLD.deriveFont(17f));
        JLabel route=new JLabel(esc(trip.fromStop())+"  →  "+esc(trip.toStop()));
        route.setForeground(new Color(0xD8E6F2));
        head.add(title,BorderLayout.NORTH); head.add(route,BorderLayout.CENTER);

        JPanel journey=new JPanel(new GridLayout(1,3,10,0)); journey.setOpaque(false);
        journey.add(info("BOARDING",trip.fromStop(),trip.boardAt().format(DateTimeFormatter.ofPattern("HH:mm"))));
        journey.add(info("TRAVEL DATE",trip.boardAt().format(DateTimeFormatter.ofPattern("dd MMM yyyy")),"Fare: "+UI.money(trip.farePerSeat())+" / seat"));
        journey.add(info("GET OFF",trip.toStop(),trip.alightAt().format(DateTimeFormatter.ofPattern("HH:mm"))));
        JPanel journeyBox=UI.surface(); journeyBox.setLayout(new BorderLayout()); journeyBox.add(journey);

        grid=new SeatGrid(trip.totalSeats(),this::clicked);
        JPanel center=new JPanel(new BorderLayout(0,10)); center.setOpaque(false);
        JLabel front=new JLabel("▲  FRONT / DRIVER",SwingConstants.CENTER); front.setForeground(UI.MUTED); front.setFont(UI.SMALL.deriveFont(Font.BOLD));
        JPanel wrap=new JPanel(new FlowLayout(FlowLayout.CENTER,10,12)); wrap.setOpaque(false); wrap.add(grid);
        center.add(front,BorderLayout.NORTH); center.add(UI.scroll(wrap),BorderLayout.CENTER);
        center.add(SeatGrid.legend("Available","Your selection","Taken"),BorderLayout.SOUTH);

        JPanel bottom=UI.roundPanel(Color.WHITE,16); bottom.setLayout(new BorderLayout(10,0));
        bottom.setBorder(new CompoundBorder(new LineBorder(UI.BORDER),new EmptyBorder(12,14,12,14)));
        summary.setFont(UI.BOLD); summary.setForeground(UI.PRIMARY);
        JLabel limit=UI.muted("Maximum "+BookingService.MAX_SEATS+" seats per booking");
        JPanel left=new JPanel(new BorderLayout(0,3)); left.setOpaque(false); left.add(summary,BorderLayout.NORTH); left.add(limit,BorderLayout.SOUTH);
        JButton confirm=UI.button("Confirm booking  →",UI.ACCENT), cancel=UI.outlineButton("Cancel");
        confirm.addActionListener(e->UI.safe(this,this::confirmBooking)); cancel.addActionListener(e->dispose());
        JPanel buttons=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0)); buttons.setOpaque(false); buttons.add(cancel); buttons.add(confirm);
        bottom.add(left,BorderLayout.CENTER); bottom.add(buttons,BorderLayout.EAST);

        JPanel main=new JPanel(new BorderLayout(12,12)); main.setBorder(new EmptyBorder(14,14,14,14)); main.setBackground(UI.BG);
        main.add(head,BorderLayout.NORTH);
        JPanel body=new JPanel(new BorderLayout(10,10)); body.setOpaque(false); body.add(journeyBox,BorderLayout.NORTH); body.add(center,BorderLayout.CENTER);
        main.add(body,BorderLayout.CENTER); main.add(bottom,BorderLayout.SOUTH);
        setContentPane(main);
        setSize(720,700); setLocationRelativeTo(owner);
        UI.safe(this,this::reloadTaken);
    }

    private JPanel info(String a,String b,String c){
        JPanel p=new JPanel(new BorderLayout(2,2)); p.setOpaque(false);
        JLabel x=new JLabel(a); x.setFont(UI.SMALL.deriveFont(Font.BOLD)); x.setForeground(UI.MUTED);
        JLabel y=new JLabel("<html><b>"+esc(b)+"</b><br>"+esc(c)+"</html>"); y.setForeground(UI.TEXT);
        p.add(x,BorderLayout.NORTH); p.add(y,BorderLayout.CENTER); return p;
    }

    private void reloadTaken() throws Exception{taken=BookingService.unavailableSeats(trip.scheduleId(),trip.fromKm(),trip.toKm());selected.removeAll(taken);paintSeats();}
    private void clicked(int seat){
        if(taken.contains(seat))return;
        if(!selected.remove(seat)){
            if(selected.size()>=BookingService.MAX_SEATS){UI.warn(this,"You can select at most "+BookingService.MAX_SEATS+" seats.");return;}
            selected.add(seat);
        }
        paintSeats();
    }
    private void paintSeats(){
        for(int s=1;s<=trip.totalSeats();s++){
            if(taken.contains(s))grid.setState(s,SeatGrid.State.BOOKED,"Taken for this journey");
            else if(selected.contains(s))grid.setState(s,SeatGrid.State.SELECTED,"Selected — click to deselect");
            else grid.setState(s,SeatGrid.State.FREE,"Available");
        }
        BigDecimal total=trip.farePerSeat().multiply(BigDecimal.valueOf(selected.size()));
        summary.setText(selected.isEmpty()?"Choose your seat(s)":"Seats "+selected+"   •   Total "+UI.money(total));
    }
    private void confirmBooking() throws Exception{
        if(selected.isEmpty())throw new IllegalArgumentException("Select at least one seat.");
        BigDecimal total=trip.farePerSeat().multiply(BigDecimal.valueOf(selected.size()));
        if(!UI.confirm(this,"Confirm "+selected.size()+" seat(s) for "+UI.money(total)+"?"))return;
        int id;
        try{id=BookingService.book(Session.userId,trip,new ArrayList<>(selected));}
        catch(IllegalStateException e){reloadTaken();throw e;}
        Ticket t=BookingService.getTicket(id,Session.userId); dispose(); TicketUtil.preview(getOwner(),t);
    }
    private static String esc(String s){return s==null?"":s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");}
}
