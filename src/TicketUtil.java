package ProjectIV;

import javax.swing.*;
import java.awt.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/** Ticket preview, printing and HTML download. */
final class TicketUtil {
    private TicketUtil(){}

    static String esc(String s){return s==null?"":s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;");}

    private static void row(StringBuilder sb,String label,String value){
        sb.append("<tr><td style='padding:9px;background:#F8FAFC;color:#64748B'><b>").append(esc(label))
          .append("</b></td><td style='padding:9px;color:#172033'>").append(esc(value)).append("</td></tr>");
    }

    static String html(Ticket t){
        boolean ok="CONFIRMED".equals(t.status);
        String accent=ok?"#0EA5A4":"#DC3545";
        StringBuilder sb=new StringBuilder("<!doctype html><html><head><meta charset='UTF-8'><style>"
                +"body{font-family:Arial,sans-serif;background:#F6F8FB;padding:24px;color:#172033}"
                +".ticket{width:520px;margin:auto;background:#fff;border:1px solid #E2E8F0;border-radius:18px;overflow:hidden}"
                +".head{background:#0F2742;color:#fff;padding:22px}.code{font-size:26px;font-weight:bold;letter-spacing:1px}"
                +".small{color:#BFD2E4}.route{padding:18px;border-bottom:1px dashed #CBD5E1;font-size:20px;font-weight:bold}"
                +"table{width:100%;border-collapse:collapse}.foot{padding:15px;background:#F8FAFC;color:#64748B;font-size:12px}"
                +"</style></head><body><div class='ticket'>");
        sb.append("<div class='head'><div style='font-size:13px'>BUSGO • DIGITAL TICKET</div><div class='code'>").append(t.no())
          .append("</div><div class='small'>Bus Reservation System</div></div>");
        sb.append("<div class='route'>").append(esc(t.fromStop)).append(" &nbsp;→&nbsp; ").append(esc(t.toStop))
          .append("<div style='font-size:12px;color:#64748B;margin-top:6px'>").append(esc(t.route)).append("</div></div>");
        sb.append("<table>");
        row(sb,"Status",t.status); row(sb,"Passenger",t.passenger); row(sb,"Phone",t.phone);
        row(sb,"Bus",t.busName+" ("+t.busNumber+", "+t.busType+")"); row(sb,"Travel date",t.travelDate);
        row(sb,"Boarding",t.fromStop+" • "+t.boardAt); row(sb,"Get off",t.toStop+" • "+t.alightAt);
        row(sb,"Seat(s)",t.seats+" ("+t.seatCount+")"); row(sb,"Total fare",UI.money(t.total)); row(sb,"Booked on",t.bookedAt);
        sb.append("</table><div class='foot'><b style='color:").append(accent).append("'>")
          .append(ok?"CONFIRMED • Please arrive 15 minutes before boarding.":"CANCELLED • This ticket is not valid.")
          .append("</b><br><br>Keep your ticket number ").append(esc(t.no())).append(" for support.</div></div></body></html>");
        return sb.toString();
    }

    private static void requireValid(Ticket t){if(!"CONFIRMED".equals(t.status))throw new IllegalStateException("Cancelled tickets cannot be printed or downloaded.");}

    static void print(Component parent,Ticket t){
        UI.safe(parent,()->{requireValid(t);JEditorPane ep=new JEditorPane("text/html",html(t));ep.setEditable(false);ep.print();});
    }

    static void save(Component parent,Ticket t){
        UI.safe(parent,()->{
            requireValid(t); JFileChooser fc=new JFileChooser(); fc.setSelectedFile(new java.io.File("Ticket_"+t.no()+".html"));
            if(fc.showSaveDialog(parent)!=JFileChooser.APPROVE_OPTION)return;
            Files.writeString(fc.getSelectedFile().toPath(),html(t),StandardCharsets.UTF_8);
            UI.info(parent,"Ticket saved. Open the HTML file in a browser to print it or save it as PDF.");
        });
    }

    static void preview(Component parent,Ticket t){
        Window owner=parent instanceof Window w?w:SwingUtilities.getWindowAncestor(parent);
        JDialog d=new JDialog(owner,"Ticket "+t.no(),Dialog.ModalityType.APPLICATION_MODAL);
        JEditorPane ep=new JEditorPane("text/html",html(t));ep.setEditable(false);
        JButton print=UI.button("Print",UI.ACCENT),save=UI.button("Download",UI.OK),close=UI.outlineButton("Close");
        print.addActionListener(e->print(d,t));save.addActionListener(e->save(d,t));close.addActionListener(e->d.dispose());
        JPanel buttons=new JPanel(new FlowLayout(FlowLayout.CENTER,10,9));buttons.setBackground(Color.WHITE);
        buttons.add(print);buttons.add(save);buttons.add(close);
        d.add(new JScrollPane(ep),BorderLayout.CENTER);d.add(buttons,BorderLayout.SOUTH);
        d.setSize(600,650);d.setLocationRelativeTo(parent);d.setVisible(true);
    }
}
