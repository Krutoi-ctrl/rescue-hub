package rescuehub.view;
import rescuehub.model.*;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.function.Consumer;
public final class ReportForm extends JDialog {
    private final JComboBox<ReportKind> kind=new JComboBox<>(ReportKind.values());private final JComboBox<Species> species=new JComboBox<>(Species.values());private final JComboBox<Size> size=new JComboBox<>(Size.values());private final JComboBox<rescuehub.model.Color> color=new JComboBox<>(rescuehub.model.Color.values());private final JComboBox<District> district=new JComboBox<>(District.values());private final JTextField date=new JTextField(LocalDate.now().toString()), contact=new JTextField();private final JTextArea desc=new JTextArea(5,28);
    public ReportForm(JFrame owner,Report original,Consumer<Report> save){super(owner,original==null?"Новое объявление":"Редактирование #"+original.id(),true);setDefaultCloseOperation(DISPOSE_ON_CLOSE);JPanel content=new JPanel(new BorderLayout(10,12));content.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));content.add(Ui.heading(getTitle(),22),BorderLayout.NORTH);JPanel fields=new JPanel(new GridBagLayout());GridBagConstraints g=new GridBagConstraints();g.insets=new Insets(5,5,5,5);g.fill=GridBagConstraints.HORIZONTAL;g.anchor=GridBagConstraints.NORTHWEST;desc.setLineWrap(true);desc.setWrapStyleWord(true);
        String[] labels={"Тип","Вид животного","Размер","Окрас","Район","Дата (ГГГГ-ММ-ДД)","Описание (10–500)","Учебный контакт"};Component[] components={kind,species,size,color,district,date,Ui.scroll(desc),contact};for(int i=0;i<labels.length;i++){g.gridy=i;g.gridx=0;g.weightx=0;fields.add(new JLabel(labels[i]),g);g.gridx=1;g.weightx=1;fields.add(components[i],g);}content.add(fields,BorderLayout.CENTER);
        if(original!=null){kind.setSelectedItem(original.kind());species.setSelectedItem(original.species());size.setSelectedItem(original.size());color.setSelectedItem(original.color());district.setSelectedItem(original.district());date.setText(original.eventDate().toString());desc.setText(original.description());contact.setText(original.contact());}
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT));JButton cancel=Ui.button("Отмена"), submit=Ui.primary("Сохранить");actions.add(cancel);actions.add(submit);cancel.addActionListener(e->dispose());submit.addActionListener(e->{try{LocalDate d=LocalDate.parse(date.getText().strip());Report r=new Report(original==null?0:original.id(),(ReportKind)kind.getSelectedItem(),(Species)species.getSelectedItem(),(Size)size.getSelectedItem(),(rescuehub.model.Color)color.getSelectedItem(),(District)district.getSelectedItem(),d,desc.getText(),contact.getText(),ReportStatus.OPEN,null);submit.setEnabled(false);cancel.setEnabled(false);setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
            // MainFrame calls save asynchronously and re-enables this dialog on error.
            save.accept(r);
        }catch(Exception ex){JOptionPane.showMessageDialog(this,"Введите дату в формате ГГГГ-ММ-ДД и заполните поля.");submit.setEnabled(true);cancel.setEnabled(true);}});content.add(actions,BorderLayout.SOUTH);setContentPane(content);pack();setMinimumSize(new Dimension(520,480));setLocationRelativeTo(owner);
    }
    public void finish(boolean ok){if(ok){dispose();return;}setDefaultCloseOperation(DISPOSE_ON_CLOSE);enableButtons(getContentPane());}
    private void enableButtons(Container c){for(Component child:c.getComponents()){if(child instanceof JButton b)b.setEnabled(true);if(child instanceof Container sub)enableButtons(sub);}}
}
