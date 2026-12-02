package rescuehub.view;
import rescuehub.model.*;
import rescuehub.service.MatchService;
import javax.swing.*;
import java.awt.*;
public final class DashboardPanel extends JPanel {
    private final JLabel[] values=new JLabel[4];
    public DashboardPanel(Runnable search,Runnable catalog) {
        super(new BorderLayout(12,20));setOpaque(false);
        JPanel top=new JPanel(new GridLayout(2,1,0,6));top.setOpaque(false);top.add(Ui.heading("Сводка волонтёрского центра",26));top.add(new JLabel("Объявления, совпадения и результаты поиска в одном месте."));add(top,BorderLayout.NORTH);
        JPanel body=new JPanel();body.setOpaque(false);body.setLayout(new BoxLayout(body,BoxLayout.Y_AXIS));
        JPanel cards=new JPanel(new GridLayout(1,4,12,0));cards.setOpaque(false);String[] names={"Активные потерянные","Активные найденные","На проверке","Завершённые пары"};
        for(int i=0;i<4;i++){ JPanel p=new JPanel(new BorderLayout(4,10));p.setBackground(java.awt.Color.WHITE);p.setBorder(BorderFactory.createEmptyBorder(18,15,18,15));p.add(new JLabel(names[i]),BorderLayout.NORTH);values[i]=Ui.heading("—",36);values[i].setForeground(Ui.ACCENT);p.add(values[i],BorderLayout.CENTER);cards.add(p); }
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE,130));body.add(cards);body.add(Box.createVerticalStrut(24));
        JPanel how=new JPanel(new BorderLayout(8,12));how.setBackground(java.awt.Color.WHITE);how.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));how.add(Ui.heading("Как работает RESCUE HUB",20),BorderLayout.NORTH);JTextArea text=new JTextArea("1. Добавьте объявление о потерянном или найденном животном.\n\n2. Запустите поиск — система сравнит район, окрас, дату и размер.\n\n3. Проверьте кандидатов с оценкой от 50 баллов и примите решение.\n\n4. Подтверждение автоматически завершит оба объявления.");text.setEditable(false);text.setLineWrap(true);text.setWrapStyleWord(true);text.setFont(text.getFont().deriveFont(15f));how.add(text,BorderLayout.CENTER);JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));actions.setOpaque(false);JButton s=Ui.primary("Найти совпадения");s.addActionListener(e->search.run());JButton c=Ui.button("Открыть каталог");c.addActionListener(e->catalog.run());actions.add(s);actions.add(c);how.add(actions,BorderLayout.SOUTH);body.add(how);add(body,BorderLayout.CENTER);
    }
    public void setData(MatchService.Snapshot data){ long[] n={data.reports().stream().filter(r->r.kind()==ReportKind.LOST&&r.status()==ReportStatus.OPEN).count(),data.reports().stream().filter(r->r.kind()==ReportKind.FOUND&&r.status()==ReportStatus.OPEN).count(),data.matches().stream().filter(m->m.status()==MatchStatus.PENDING).count(),data.matches().stream().filter(m->m.status()==MatchStatus.CONFIRMED).count()};for(int i=0;i<n.length;i++)values[i].setText(Long.toString(n[i])); }
}
