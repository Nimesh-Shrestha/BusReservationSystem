package ProjectIV;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

/** Passenger search: visual bus cards, sorting/filtering and stop-to-stop fare preview. */
final class SearchPanel extends JPanel implements Refreshable {
    private static final DateTimeFormatter HM = DateTimeFormatter.ofPattern("HH:mm");
    private final JComboBox<String> from = new JComboBox<>(), to = new JComboBox<>();
    private final JSpinner date = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
    private final JComboBox<String> typeFilter = new JComboBox<>(new String[]{"All bus types","AC","Deluxe","Tourist","VIP","Normal"});
    private final JComboBox<String> sort = new JComboBox<>(new String[]{"Departure time","Lowest fare","Seats available"});
    private final JPanel results = new JPanel();
    private final JLabel info = new JLabel("Search for a route to see available buses.");
    private final JLabel count = new JLabel("");
    private final JLabel routeHint = new JLabel(" ");
    private List<Trip> trips = new ArrayList<>();
    private boolean initialized = false;

    SearchPanel() {
        setLayout(new BorderLayout(14, 14));
        setBorder(new EmptyBorder(18, 20, 18, 20));
        setBackground(UI.BG);

        JPanel hero = UI.roundPanel(UI.PRIMARY, 20);
        hero.setLayout(new BorderLayout(8, 12));
        hero.setBorder(new EmptyBorder(20, 22, 20, 22));

        JLabel title = new JLabel("Where are you going?");
        title.setForeground(Color.WHITE); title.setFont(UI.HERO);
        JLabel sub = new JLabel("Search any boarding point and any later stop. Your segment fare is calculated automatically.");
        sub.setForeground(new Color(0xC8D9E8)); sub.setFont(UI.BASE);

        JPanel top = new JPanel(new BorderLayout(0,5)); top.setOpaque(false);
        top.add(title,BorderLayout.NORTH); top.add(sub,BorderLayout.CENTER);

        from.setEditable(true); to.setEditable(true);
        date.setEditor(new JSpinner.DateEditor(date, "dd MMM yyyy"));
        styleCombo(from); styleCombo(to); styleCombo(typeFilter); styleCombo(sort);

        JButton search = UI.button("Search Buses", UI.ACCENT);
        JButton swap = UI.outlineButton("↔");
        swap.setToolTipText("Swap boarding and destination");
        search.addActionListener(e -> UI.safe(this, this::search));
        swap.addActionListener(e -> {
            Object a=from.getEditor().getItem(), b=to.getEditor().getItem();
            from.setSelectedItem(b); to.setSelectedItem(a);
        });

        JPanel fields = new JPanel(new GridBagLayout()); fields.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets=new Insets(3,4,3,4); g.fill=GridBagConstraints.HORIZONTAL; g.weighty=1;
        addField(fields,g,0,"FROM",from,2); addField(fields,g,2,"TO",to,2);
        g.gridx=4; g.weightx=0; fields.add(swap,g);
        addField(fields,g,5,"TRAVEL DATE",date,2);
        g.gridx=7; g.weightx=0; fields.add(search,g);
        hero.add(top,BorderLayout.NORTH); hero.add(fields,BorderLayout.CENTER);

        JPanel filters = UI.surface();
        filters.setLayout(new BorderLayout(8,0));
        filters.setBorder(new CompoundBorder(new LineBorder(UI.BORDER),new EmptyBorder(9,12,9,12)));
        JPanel left=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0)); left.setOpaque(false);
        left.add(new JLabel("Filter by bus type:")); left.add(typeFilter);
        left.add(new JLabel("Sort by:")); left.add(sort);
        left.add(count);
        filters.add(left,BorderLayout.WEST);
        typeFilter.addActionListener(e -> renderResults());
        sort.addActionListener(e -> renderResults());

        results.setLayout(new BoxLayout(results,BoxLayout.Y_AXIS));
        results.setBackground(UI.BG);
        JScrollPane scroll=UI.scroll(results);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        JPanel footer=new JPanel(new BorderLayout(8,0)); footer.setOpaque(false);
        info.setForeground(UI.MUTED);
        footer.add(info,BorderLayout.WEST);
        footer.add(routeHint,BorderLayout.EAST);

        JPanel center=new JPanel(new BorderLayout(0,10)); center.setOpaque(false);
        center.add(filters,BorderLayout.NORTH); center.add(scroll,BorderLayout.CENTER);

        add(hero,BorderLayout.NORTH);
        add(center,BorderLayout.CENTER);
        add(footer,BorderLayout.SOUTH);
    }

    private void addField(JPanel p,GridBagConstraints g,int x,String label,JComponent c,int span){
        g.gridx=x; g.weightx=1;
        JPanel box=new JPanel(new BorderLayout(0,3)); box.setOpaque(false);
        JLabel l=new JLabel(label); l.setForeground(new Color(0xAFC5D9)); l.setFont(UI.SMALL.deriveFont(Font.BOLD));
        box.add(l,BorderLayout.NORTH); box.add(c,BorderLayout.CENTER);
        g.gridwidth=span; p.add(box,g); g.gridwidth=1;
    }

    private void styleCombo(JComboBox<?> c){
        c.setBackground(Color.WHITE); c.setForeground(UI.TEXT);
        c.setFont(UI.BASE); c.setPreferredSize(new Dimension(155,38));
    }

    @Override public void refresh() {
        UI.safe(this, () -> {
            String f=text(from), t=text(to);
            from.removeAllItems(); to.removeAllItems();
            for(Object[] r:Db.rows("SELECT DISTINCT stop_name FROM route_stop ORDER BY stop_name")){
                from.addItem(Db.s(r[0])); to.addItem(Db.s(r[0]));
            }

            if(!f.isEmpty()) from.setSelectedItem(f);
            if(!t.isEmpty()) to.setSelectedItem(t);

            // First visit: make the passenger screen useful immediately.
            // If the database has upcoming schedules, select the first available
            // route/date automatically and show its buses without requiring a
            // second manual setup step.
            if(!initialized) {
                initialized = true;
                List<Object[]> routes = Db.rows(
                        "SELECT r.source, r.destination FROM schedule s " +
                        "JOIN bus b ON b.bus_id=s.bus_id JOIN route r ON r.route_id=s.route_id " +
                        "WHERE s.travel_date >= CURDATE() AND s.status='Active' AND b.status='Active' " +
                        "ORDER BY s.travel_date, s.departure_time LIMIT 1");
                if(!routes.isEmpty()) {
                    from.setSelectedItem(Db.s(routes.get(0)[0]));
                    to.setSelectedItem(Db.s(routes.get(0)[1]));
                    Object d=Db.scalar("SELECT MIN(s.travel_date) FROM schedule s " +
                            "JOIN bus b ON b.bus_id=s.bus_id WHERE s.travel_date >= CURDATE() " +
                            "AND s.status='Active' AND b.status='Active'");
                    if(d!=null) {
                        try { date.setValue(java.sql.Date.valueOf(Db.s(d))); } catch(Exception ignored) {}
                    }
                    search();
                } else {
                    info.setText("No upcoming buses are scheduled yet. Ask the admin to add a route, bus and schedule.");
                }
            }
        });
    }

    private static String text(JComboBox<String> box){
        Object o=box.getEditor().getItem(); return o==null?"":o.toString().trim();
    }

    void searchRoute(int routeId) throws Exception {
        List<Object[]> r=Db.rows("SELECT source,destination FROM route WHERE route_id=?", routeId);
        if(r.isEmpty()) throw new IllegalArgumentException("Route is no longer available.");
        from.setSelectedItem(Db.s(r.get(0)[0]));
        to.setSelectedItem(Db.s(r.get(0)[1]));
        List<Object[]> next = Db.rows(
                "SELECT s.travel_date FROM schedule s " +
                "JOIN bus b ON b.bus_id=s.bus_id " +
                "JOIN route_stop fs ON fs.route_id=s.route_id AND TRIM(LOWER(fs.stop_name))=TRIM(LOWER(?)) " +
                "JOIN route_stop ts ON ts.route_id=s.route_id AND TRIM(LOWER(ts.stop_name))=TRIM(LOWER(?)) " +
                "WHERE s.route_id=? AND s.status='Active' AND b.status='Active' " +
                "AND s.travel_date >= CURDATE() AND fs.distance_km < ts.distance_km " +
                "AND (s.travel_date > CURDATE() OR s.departure_time >= CURTIME()) " +
                "ORDER BY s.travel_date, s.departure_time LIMIT 1",
                Db.s(r.get(0)[0]), Db.s(r.get(0)[1]), routeId);
        if(next.isEmpty()) throw new IllegalStateException("This route has no searchable upcoming bus. Check that its origin/destination stops and active schedule are configured.");
        Object d = next.get(0)[0];
        date.setValue(java.sql.Date.valueOf(Db.s(d)));
        trips = BookingService.search(Db.s(r.get(0)[0]), Db.s(r.get(0)[1]), java.sql.Date.valueOf(Db.s(d)).toLocalDate(), routeId);
        renderResults();
        info.setText(trips.isEmpty() ? "No buses are currently available for this route/date. Try another date." :
                trips.size()+" bus service(s) found. Choose a bus to continue.");
        routeHint.setText(Db.s(r.get(0)[0])+"  →  "+Db.s(r.get(0)[1])+"   •   "+d);
    }

    private void search() throws Exception {
        String f=text(from), t=text(to);
        if(f.isEmpty()||t.isEmpty()) throw new IllegalArgumentException("Please choose both the boarding and destination stops.");
        if(f.equalsIgnoreCase(t)) throw new IllegalArgumentException("Boarding and destination stops must be different.");
        Date selected = (Date) date.getValue();
        Calendar cal = Calendar.getInstance();
        cal.setTime(selected);
        LocalDate d = LocalDate.of(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH));
        if(d.isBefore(LocalDate.now())) throw new IllegalArgumentException("The travel date cannot be in the past.");
        trips=BookingService.search(f,t,d);
        renderResults();
        info.setText(trips.isEmpty() ? "No buses found. Try another date, stop or route." :
                trips.size()+" bus service(s) found. Choose a bus to continue.");
        routeHint.setText(f+"  →  "+t+"   •   "+d.format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
    }

    private void renderResults(){
        results.removeAll();
        List<Trip> view=new ArrayList<>(trips);
        String type=(String)typeFilter.getSelectedItem();
        if(type!=null && !"All bus types".equals(type))
            view.removeIf(x->!x.busType().equalsIgnoreCase(type));
        String s=(String)sort.getSelectedItem();
        if("Lowest fare".equals(s)) view.sort(Comparator.comparing(Trip::farePerSeat));
        else if("Seats available".equals(s)) view.sort(Comparator.comparing(Trip::seatsLeft).reversed());
        else view.sort(Comparator.comparing(Trip::boardAt));

        count.setText(view.isEmpty() ? "" : "  "+view.size()+" shown");
        for(Trip t:view) results.add(card(t));
        if(view.isEmpty()){
            JPanel empty=UI.roundPanel(Color.WHITE,18); empty.setLayout(new BorderLayout(8,8));
            empty.setBorder(new EmptyBorder(35,25,35,25));
            JLabel a=new JLabel("No matching buses",SwingConstants.CENTER); a.setFont(UI.TITLE); a.setForeground(UI.PRIMARY);
            JLabel b=new JLabel("Try another bus type or search again with different stops.",SwingConstants.CENTER); b.setForeground(UI.MUTED);
            empty.add(a,BorderLayout.CENTER); empty.add(b,BorderLayout.SOUTH);
            results.add(empty);
        }
        results.revalidate(); results.repaint();
    }

    private JPanel card(Trip t){
        JPanel p=UI.roundPanel(Color.WHITE,18);
        p.setLayout(new BorderLayout(16,0));
        p.setBorder(new CompoundBorder(new LineBorder(UI.BORDER),new EmptyBorder(15,18,15,15)));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE,145));

        JPanel bus=new JPanel(new BorderLayout(0,4)); bus.setOpaque(false); bus.setPreferredSize(new Dimension(210,80));
        JLabel name=new JLabel(esc(t.busName())); name.setFont(UI.BOLD.deriveFont(16f)); name.setForeground(UI.PRIMARY);
        JLabel no=new JLabel(t.busNumber()+"  •  "+t.busType()); no.setForeground(UI.MUTED);
        JLabel route=new JLabel(t.route()); route.setForeground(UI.MUTED); route.setFont(UI.SMALL);
        bus.add(name,BorderLayout.NORTH); bus.add(no,BorderLayout.CENTER); bus.add(route,BorderLayout.SOUTH);

        JPanel journey=new JPanel(new GridLayout(2,3,12,3)); journey.setOpaque(false);
        journey.add(label("BOARD")); journey.add(label("TRAVEL")); journey.add(label("GET OFF"));
        journey.add(big(t.boardAt().format(HM))); journey.add(big("→")); journey.add(big(t.alightAt().format(HM)));
        JPanel info=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0)); info.setOpaque(false);
        info.add(badge(t.seatsLeft()+" seats left", t.seatsLeft()<=5?UI.WARN:UI.OK));
        info.add(badge("Segment fare",UI.ACCENT));
        journey.add(info); // fills next row first cell; visual remains compact

        JPanel price=new JPanel(new BorderLayout(0,6)); price.setOpaque(false); price.setPreferredSize(new Dimension(150,80));
        JLabel fare=new JLabel(UI.money(t.farePerSeat()),SwingConstants.RIGHT); fare.setFont(UI.BOLD.deriveFont(20f)); fare.setForeground(UI.PRIMARY);
        JLabel each=new JLabel("per passenger",SwingConstants.RIGHT); each.setForeground(UI.MUTED); each.setFont(UI.SMALL);
        JButton fareTable=UI.outlineButton("Fare table");
        fareTable.addActionListener(e->UI.safe(this,()->new FareTableDialog(SwingUtilities.getWindowAncestor(this),t).setVisible(true)));
        JButton book=UI.button("Select seats  ›",UI.ACCENT); book.addActionListener(e->UI.safe(this,()->book(t)));
        JPanel actions=new JPanel(new GridLayout(2,1,0,5)); actions.setOpaque(false); actions.add(fareTable); actions.add(book);
        price.add(fare,BorderLayout.NORTH); price.add(each,BorderLayout.CENTER); price.add(actions,BorderLayout.SOUTH);

        p.add(bus,BorderLayout.WEST); p.add(journey,BorderLayout.CENTER); p.add(price,BorderLayout.EAST);
        return p;
    }

    private JLabel label(String s){ JLabel l=new JLabel(s); l.setFont(UI.SMALL.deriveFont(Font.BOLD)); l.setForeground(UI.MUTED); return l; }
    private JLabel big(String s){ JLabel l=new JLabel(s); l.setFont(UI.BOLD.deriveFont(18f)); l.setForeground(UI.TEXT); return l; }
    private JLabel badge(String s,Color c){
        JLabel l=new JLabel(s); l.setOpaque(true); l.setForeground(c.equals(UI.WARN)?new Color(0x7A4A00):c);
        l.setBackground(new Color(c.getRed(),c.getGreen(),c.getBlue(),28));
        l.setBorder(new EmptyBorder(4,7,4,7)); l.setFont(UI.SMALL.deriveFont(Font.BOLD)); return l;
    }
    private static String esc(String s){return s==null?"":s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");}

    private void book(Trip trip) throws Exception {
        if(trip.seatsLeft()<=0) throw new IllegalStateException("No seats are left for this journey.");
        new SeatSelectionDialog(SwingUtilities.getWindowAncestor(this),trip).setVisible(true);
        // Re-search after the dialog closes so availability is always fresh.
        search();
    }
}
