package rescuehub;
import rescuehub.repository.SQLiteConnection;
import rescuehub.view.MainFrame;
import javax.swing.*;
import java.awt.Font;
import java.nio.file.Path;
public final class Main {
    public static void main(String[] args){SwingUtilities.invokeLater(()->{try{UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());}catch(Exception ignored){}for(Object key:UIManager.getDefaults().keySet().toArray()){if(UIManager.get(key) instanceof Font f)UIManager.put(key,new javax.swing.plaf.FontUIResource(f.deriveFont(14f)));}new MainFrame(new SQLiteConnection(Path.of("data","rescue_hub.db"))).setVisible(true);});}
}
