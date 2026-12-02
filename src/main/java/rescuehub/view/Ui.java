package rescuehub.view;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import rescuehub.model.Report;
final class Ui {
    static final Color BG=new Color(243,246,245), INK=new Color(29,47,47), ACCENT=new Color(27,112,103);
    static JButton button(String text) { JButton b=new JButton(text); b.setFocusPainted(false); b.setMargin(new Insets(9,14,9,14)); return b; }
    static JButton primary(String text) { JButton b=button(text); b.setBackground(ACCENT); b.setForeground(Color.WHITE); b.setOpaque(true); b.setBorderPainted(false); return b; }
    static JLabel heading(String text,int size) { JLabel l=new JLabel(text); l.setFont(l.getFont().deriveFont(Font.BOLD,(float)size)); l.setForeground(INK); return l; }
    static JTable table(String... names) { JTable t=new JTable(new DefaultTableModel(names,0){ @Override public boolean isCellEditable(int r,int c){return false;} }); t.setRowHeight(32);t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);t.setFillsViewportHeight(true);t.getTableHeader().setReorderingAllowed(false); return t; }
    static void clear(JTable t){ ((DefaultTableModel)t.getModel()).setRowCount(0); }
    static void row(JTable t,Object... data){ ((DefaultTableModel)t.getModel()).addRow(data); }
    static JTextArea details(Report r) { JTextArea a=new JTextArea("Объявление #"+r.id()+" — "+r.kind()+"\n\nВид: "+r.species()+"\nРазмер: "+r.size()+"\nОкрас: "+r.color()+"\nРайон: "+r.district()+"\nДата происшествия: "+r.eventDate()+"\nСтатус: "+r.status()+"\nСоздано (UTC): "+r.createdAt()+"\n\nОписание:\n"+r.description()+"\n\nКонтакт: "+r.contact()); a.setEditable(false);a.setLineWrap(true);a.setWrapStyleWord(true);a.setBorder(BorderFactory.createEmptyBorder(12,12,12,12)); return a; }
    static JScrollPane scroll(Component c){ JScrollPane s=new JScrollPane(c);s.setBorder(BorderFactory.createLineBorder(new Color(217,226,224)));return s; }
}
