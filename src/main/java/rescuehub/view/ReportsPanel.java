package rescuehub.view;
import rescuehub.model.*;
import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
public final class ReportsPanel extends JPanel {
    private final JTable lost=Ui.table("ID","Вид","Окрас","Размер","Район","Дата","Статус"), found=Ui.table("ID","Вид","Окрас","Размер","Район","Дата","Статус");
    private final JTabbedPane tabs=new JTabbedPane(); private final JTextField search=new JTextField(18);
    private final JComboBox<Object> district=filter(District.values()),species=filter(Species.values()),status=filter(ReportStatus.values());
    private final JComboBox<String> sort=new JComboBox<>(new String[]{"Сначала новые","Сначала старые"});
    private final JLabel count=new JLabel("Загрузка..."); private List<Report> data=List.of();
    private static JComboBox<Object> filter(Object[] values){ JComboBox<Object> box=new JComboBox<>();box.addItem("Все");for(Object v:values)box.addItem(v);return box; }
    public ReportsPanel(Consumer<Report> open){ super(new BorderLayout(8,12));setOpaque(false);JPanel top=new JPanel(new BorderLayout(4,8));top.setOpaque(false);top.add(Ui.heading("Каталог объявлений",26),BorderLayout.NORTH);
        JPanel filters=new JPanel(new FlowLayout(FlowLayout.LEFT,7,5));filters.setOpaque(false);filters.add(new JLabel("Поиск:"));filters.add(search);filters.add(new JLabel("Район:"));filters.add(district);filters.add(new JLabel("Вид:"));filters.add(species);filters.add(new JLabel("Статус:"));filters.add(status);filters.add(sort);top.add(filters,BorderLayout.CENTER);add(top,BorderLayout.NORTH);
        tabs.addTab("Потерялись",Ui.scroll(lost));tabs.addTab("Найдены",Ui.scroll(found));add(tabs,BorderLayout.CENTER);
        JPanel bottom=new JPanel(new BorderLayout());bottom.setOpaque(false);bottom.add(count,BorderLayout.WEST);JButton details=Ui.primary("Открыть подробности");details.addActionListener(e->{ Report r=selected();if(r!=null)open.accept(r);else JOptionPane.showMessageDialog(this,"Выберите объявление"); });bottom.add(details,BorderLayout.EAST);add(bottom,BorderLayout.SOUTH);
        for(JTable t:List.of(lost,found))t.addMouseListener(new MouseAdapter(){public void mouseClicked(MouseEvent e){if(e.getClickCount()==2){Report r=selected();if(r!=null)open.accept(r);}}});
        search.getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){refresh();}public void removeUpdate(DocumentEvent e){refresh();}public void changedUpdate(DocumentEvent e){refresh();}});
        for(JComboBox<?> f:List.of(district,species,status,sort))f.addActionListener(e->refresh());tabs.addChangeListener(e->refresh());
    }
    private Report selected(){ JTable t=tabs.getSelectedIndex()==0?lost:found;int r=t.getSelectedRow();if(r<0)return null;int id=(Integer)t.getValueAt(r,0);return data.stream().filter(x->x.id()==id).findFirst().orElse(null); }
    public void setData(List<Report> reports){data=reports;refresh();}
    private boolean matches(JComboBox<Object> b,Object v){return b.getSelectedIndex()==0||Objects.equals(b.getSelectedItem(),v);}
    private void refresh(){Ui.clear(lost);Ui.clear(found);String q=search.getText().strip().toLowerCase(Locale.ROOT);Comparator<Report> order=Comparator.comparing(Report::eventDate);if(sort.getSelectedIndex()==0)order=order.reversed();order=order.thenComparingInt(Report::id);data.stream().filter(r->r.description().toLowerCase(Locale.ROOT).contains(q)&&matches(district,r.district())&&matches(species,r.species())&&matches(status,r.status())).sorted(order).forEach(r->Ui.row(r.kind()==ReportKind.LOST?lost:found,r.id(),r.species(),r.color(),r.size(),r.district(),r.eventDate(),r.status()));int n=(tabs.getSelectedIndex()==0?lost:found).getRowCount();count.setText(n==0?"Нет объявлений по выбранным условиям":"Объявлений: "+n);}
}
