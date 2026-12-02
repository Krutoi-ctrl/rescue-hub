package rescuehub.view;
import rescuehub.model.*;
import rescuehub.service.*;
import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.function.Consumer;
public final class MatchesPanel extends JPanel {
    private final JTable table=Ui.table("ID","Потерянное","Найденное","Оценка, %","Статус","Дата решения (UTC)");
    private final JPanel comparison=new JPanel(new GridLayout(1,2,10,0));private final JLabel score=Ui.heading("Выберите пару",17), hint=new JLabel(" ");
    private final JButton confirm=Ui.primary("Подтвердить"), reject=Ui.button("Отклонить");
    private final JCheckBox high=new JCheckBox("Только от 80 баллов");private final boolean history;private MatchService.Snapshot data=new MatchService.Snapshot(java.util.List.of(),java.util.List.of());private Integer reportFilter;
    public MatchesPanel(boolean history,Runnable search,Consumer<Match> onConfirm,Consumer<Match> onReject){super(new BorderLayout(8,10));this.history=history;setOpaque(false);
        JPanel top=new JPanel(new BorderLayout(8,8));top.setOpaque(false);top.add(Ui.heading(history?"История завершённых пар":"Проверка совпадений",26),BorderLayout.WEST);
        if(!history){JPanel tools=new JPanel(new FlowLayout(FlowLayout.RIGHT));tools.setOpaque(false);high.setOpaque(false);tools.add(high);JButton find=Ui.primary("Найти совпадения"),all=Ui.button("Все кандидаты");find.addActionListener(e->search.run());all.addActionListener(e->setReportFilter(null));tools.add(all);tools.add(find);top.add(tools,BorderLayout.EAST);}add(top,BorderLayout.NORTH);
        JPanel bottom=new JPanel(new BorderLayout(8,8));bottom.setOpaque(false);comparison.setOpaque(false);bottom.add(score,BorderLayout.NORTH);bottom.add(comparison,BorderLayout.CENTER);JPanel actions=new JPanel(new BorderLayout());actions.setOpaque(false);actions.add(hint,BorderLayout.WEST);if(!history){JPanel btn=new JPanel(new FlowLayout(FlowLayout.RIGHT));btn.setOpaque(false);btn.add(reject);btn.add(confirm);actions.add(btn,BorderLayout.EAST);}bottom.add(actions,BorderLayout.SOUTH);
        JSplitPane split=new JSplitPane(JSplitPane.VERTICAL_SPLIT,Ui.scroll(table),bottom);split.setResizeWeight(.36);split.setDividerLocation(220);split.setBorder(null);add(split,BorderLayout.CENTER);
        table.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting())showPair();});high.addActionListener(e->refresh());confirm.addActionListener(e->{Match m=selected();if(m!=null)onConfirm.accept(m);});reject.addActionListener(e->{Match m=selected();if(m!=null)onReject.accept(m);});showPair();
    }
    public void setReportFilter(Integer id){reportFilter=id;refresh();}
    public void setData(MatchService.Snapshot data){this.data=data;refresh();}
    private void refresh(){Ui.clear(table);data.matches().stream().filter(m->history?m.status()==MatchStatus.CONFIRMED:m.status()==MatchStatus.PENDING).filter(m->history||reportFilter==null||m.lostId()==reportFilter||m.foundId()==reportFilter).filter(m->history||!high.isSelected()||m.score()>=80).forEach(m->Ui.row(table,m.id(),"#"+m.lostId(),"#"+m.foundId(),m.score(),m.status(),Objects.toString(m.decidedAt(),"—")));showPair();}
    private Match selected(){int row=table.getSelectedRow();if(row<0)return null;int id=(Integer)table.getValueAt(row,0);return data.matches().stream().filter(m->m.id()==id).findFirst().orElse(null);}
    private Report report(int id){return data.reports().stream().filter(r->r.id()==id).findFirst().orElseThrow();}
    private void showPair(){comparison.removeAll();Match m=selected();confirm.setEnabled(m!=null&&!history);reject.setEnabled(m!=null&&!history);hint.setText((reportFilter==null?"":"Объявление #"+reportFilter+" | ")+(table.getRowCount()==0?"Нет записей":"Записей: "+table.getRowCount()));if(m==null){score.setText("Выберите пару для сравнения");comparison.add(new JLabel("Нет выбранного потерянного",SwingConstants.CENTER));comparison.add(new JLabel("Нет выбранного найденного",SwingConstants.CENTER));}else{Report l=report(m.lostId()),f=report(m.foundId());score.setText(m.score()+"% — "+(history?"Подтверждено: "+m.decidedAt():Objects.toString(data.breakdowns().get(m.id()),"Пара недопустима")));comparison.add(Ui.scroll(Ui.details(l)));comparison.add(Ui.scroll(Ui.details(f)));}comparison.revalidate();comparison.repaint();}
}
