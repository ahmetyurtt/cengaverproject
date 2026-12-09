import  model.Song;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;



import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.IntFunction;

//istek kuyruğu paneli ,sırada dinlenecekler arayüzü ve butonlar

public class RequestQueuePanel extends JPanel{

    private static final Color BG_DARK = new Color(11,16,31);
    private static final Color PANEL_DARK = new Color(21,29,51);
    private static final Color BAR_DARK = new Color(15,23,42);
    private static final Color TEXT_COLOR = new Color(241,245,249);
    private static final Color ACCENT = new Color(56,189,248);
    private static final Color BUTTON_DARK = new Color(30,41,70);
    private static final Color GRID_COLOR = new Color(51,65,85);
    
    //çalma ve kuyruk işlerini yapan sınıf
    private MusicPlayer player;

    //arayüzün versi
    private DefaultTableModel tableModel;

    //sırada dinlenecekler kısmı
    private JTable table;

    //şu an çalan şarkıyı gösterir
    private JLabel nowPlayingLabel;

    //şarkı çalınınca MainFrame'e haber vermek için
    private Runnable onSongPlayedListener;
    private Runnable onBeforePlayNextListener;
    public void setOnBeforePlayNextListener(Runnable l){
      this.onBeforePlayNextListener = l;
    }

    public RequestQueuePanel(MusicPlayer player){
      this.player = player;

      setLayout(new BorderLayout(10,10));
      setBackground(PANEL_DARK);
      setBorder(new EmptyBorder(15,15,15,15));

      //başlık kısmı

      JLabel title = new JLabel("Sırada Dinlenecekler",SwingConstants.CENTER);
      title.setForeground(ACCENT);
      title.setFont(new Font("SansSerif",Font.BOLD,22));
      add(title,BorderLayout.NORTH);

      String[] columns = {"Sıra","Şarkı","Sanatçı","Süre"};
      tableModel = new DefaultTableModel(columns,0){
        public boolean isCellEditable(int row,int column){
            return false;
        }
      };
      table =new JTable(tableModel);
      styleTable();

      JScrollPane scrollPane = new JScrollPane(table);
      scrollPane.getViewport().setBackground(BG_DARK);
      scrollPane.setBorder(new LineBorder(GRID_COLOR));
      add(scrollPane,BorderLayout.CENTER);

      //alt çubuk ,çalan şarkı yazısı ve butonlar
      nowPlayingLabel = new JLabel(" Şu an çalan: -");
      nowPlayingLabel.setForeground(ACCENT);
      nowPlayingLabel.setFont(new Font("SansSerif",Font.BOLD,14));

      JButton playNowButton = new JButton("Sıradaki isteği şimdi çal");
      JButton nextButton = new JButton("Sonraki Şarkı");
      JButton cancelButton = new JButton("Seçili isteği iptal et");

      styleButton(playNowButton,ACCENT,BG_DARK);
      styleButton(nextButton,BUTTON_DARK,TEXT_COLOR);
      styleButton(cancelButton,BUTTON_DARK,TEXT_COLOR);


      //sıradaki isteği şimdi çar , başındaki isteği çalar

      playNowButton.addActionListener(e ->{
        Song song = player.playRequestNow();
        if(song == null){
            JOptionPane.showMessageDialog(this,"İstek kuyruğu boş!","Uyarı", JOptionPane.WARNING_MESSAGE);
        }
        updateNowPlaying();
        refresh();
        if(song != null && onSongPlayedListener != null){
          onSongPlayedListener.run(); // MainFrame alt barını ve geçmişi günceller
        }
        
      });
      //sonraki şarkı önce istek, istekler bitince çalma listesi

      nextButton.addActionListener(e ->{
        if(onBeforePlayNextListener != null) onBeforePlayNextListener.run();
       Song song = player.playNext();
       if(song == null){
        JOptionPane.showMessageDialog(this, "Çalınacak şarkı kalmadı!", "Uyarı",JOptionPane.WARNING_MESSAGE);
       }
       updateNowPlaying();
       refresh();
       if(song != null && onSongPlayedListener != null){
        onSongPlayedListener.run();
       }
      });

      //seçili isteği ipral eder

      cancelButton.addActionListener(e ->{
        int row = table.getSelectedRow();
        if(row < 0){
          JOptionPane.showMessageDialog(this, "Önce arayüzden bir istek seç!","Uyarı",JOptionPane.WARNING_MESSAGE);
          return;
        }
        Song selected = player.getRequests()[row];
        player.cancelRequest(selected.getId());
        refresh();
      });
      JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15,10));
      buttonsPanel.setBackground(BAR_DARK);
      buttonsPanel.add(playNowButton);
      buttonsPanel.add(nextButton);
      buttonsPanel.add(cancelButton);

      JPanel buttom =new JPanel(new BorderLayout());
      buttom.setBackground(BAR_DARK);
      buttom.setBorder(new EmptyBorder(8,10,5,10));
      buttom.add(nowPlayingLabel,BorderLayout.NORTH);
      buttom.add(buttonsPanel, BorderLayout.CENTER);
      add(buttom, BorderLayout.SOUTH);

      refresh();
    }

    private void styleTable(){

      table.setBackground(BAR_DARK);
      table.setForeground(TEXT_COLOR);
      table.setFont(new Font("SansSerif", Font.PLAIN,13));
      table.setRowHeight(28);
      table.setGridColor(GRID_COLOR);
      table.setSelectionBackground(ACCENT);

      table.setSelectionForeground(BG_DARK);
      table.setFillsViewportHeight(true);

      JTableHeader header = table.getTableHeader();
      header.setBackground(PANEL_DARK);
      header.setForeground(ACCENT);
      header.setFont(new Font("SansSerif",Font.BOLD,14));
      header.setReorderingAllowed(false);

      DefaultTableCellRenderer center = new DefaultTableCellRenderer();
      center.setHorizontalAlignment(SwingConstants.CENTER);
      table.getColumnModel().getColumn(0).setCellRenderer(center);
      table.getColumnModel().getColumn(3).setCellRenderer(center);
      table.getColumnModel().getColumn(0).setMaxWidth(70);
    }
    
    private void styleButton(JButton btn, Color bgColor, Color fgColor){
      btn.setBackground(bgColor);
      btn.setForeground(fgColor);
      btn.setFont(new Font("SansSerif",Font.BOLD, 13));
      btn.setFocusPainted(false);
      btn.setOpaque(true);
      btn.setBorderPainted(false);
    }

    public void refresh(){
      tableModel.setRowCount(0);
      Song[] requests = player.getRequests();
      for(int i= 0; i< requests.length;i++){
        Song s = requests[i];
        int sec = s.getDurationInSeconds();
        tableModel.addRow(new Object[]{i + 1,s.getTitle(),s.getArtist(),String.format("%d:%02d",sec / 60 , sec % 60)

        
   
        });
      }
      updateNowPlaying();
    }

    private void updateNowPlaying(){
      Song current = player.getCurrentSong();
      if(current == null){
        nowPlayingLabel.setText("Şuan çalan: -");
      }
      else{
        nowPlayingLabel.setText("Şuan çalan: " + current.getTitle() + "-" + current.getArtist());
      }
    }
    public void setOnSongPlayedListener(Runnable listener){
      this.onSongPlayedListener = listener;
    }

   
    public void attachRequestMenu(JTable catalogTable , IntFunction<Song> songAtRow){
      JPopupMenu menu = new JPopupMenu();
      menu.setBackground(PANEL_DARK);
      menu.setBorder(new LineBorder(ACCENT));

      JMenuItem addItem = new JMenuItem("İstek olarak sıraya ekle");
      addItem.setOpaque(true);
      addItem.setBackground(PANEL_DARK);
      addItem.setForeground(TEXT_COLOR);
      addItem.setFont(new Font("SansSerif",Font.BOLD, 13));
      menu.add(addItem);

      addItem.addActionListener(e ->{
        int row = catalogTable.getSelectedRow();
        if(row >= 0){
          Song song = songAtRow.apply(catalogTable.convertRowIndexToModel(row));
          if(song != null){
            player.addRequest(song);
            refresh();
          }
        }
      });


      catalogTable.addMouseListener(new MouseAdapter() {
        
        public void mousePressed(MouseEvent e){
          showMenu(e);
        }
        public void mouseReleased(MouseEvent e){
          showMenu(e);
        }
        public void showMenu(MouseEvent e){
          if(e.isPopupTrigger()){
            int row = catalogTable.rowAtPoint(e.getPoint());
            if(row >= 0){
              catalogTable.setRowSelectionInterval(row,row);
              menu.show(e.getComponent(), e.getX(), e.getY());
            }
          }
        }

      });
    }


}
    