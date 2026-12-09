package ui;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import datastructures.DynamicSongArray;
import model.Song;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

public class CatalogPanel extends JPanel{//swing ile katalog ekranı oluşturmak için jpanelden miras aldık
    private DynamicSongArray katalog;//verileri çekeceğimiz kendi dinamik dizimiz
    private DefaultTableModel tableModel;//tablonun satır ve sütun verilerini tutan kısım burası
    private JTable songTable;//ekranda gözükecek olan asıl tablo
    private SongDeleteListener deleteListener;//şarkı silinince tetiklenecek dinleyici
    private SongUpdateListener updateListener;
    private Consumer<Song> playListener;
    // diger sekmelerle ayni koyu tema renk paleti
    private final Color BG_DARK = new Color(11, 16, 31);
    private final Color PANEL_DARK = new Color(21, 29, 51);
    private final Color BAR_DARK = new Color(15, 23, 42);
    private final Color TEXT_COLOR = new Color(241, 245, 249);
    private final Color ACCENT = new Color(56, 189, 248);
    private final Color BUTTON_DARK = new Color(30, 41, 70);
    private final Color GRID_COLOR = new Color(51, 65, 85);

    public CatalogPanel(DynamicSongArray katalog) {
        this.katalog = katalog;
        setLayout(new BorderLayout(10, 10));
        setBackground(PANEL_DARK); // arka plan koyu lacivert
        setBorder(new EmptyBorder(15, 15, 15, 15));
        // kenarlardan 15px boşluk bıraktım

        String[] sutunlar = {"ID", "Şarkı Adı", "Sanatçı", "Süre"};
        tableModel = new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; } // hücreler düzenlenemesin
        };
        songTable = new JTable(tableModel);
        styleTable(); // tablo tema ayarları

        JScrollPane scrollPane = new JScrollPane(songTable);
        scrollPane.getViewport().setBackground(BG_DARK); // boş alan koyu kalsın
        scrollPane.setBorder(new LineBorder(GRID_COLOR));
        add(scrollPane, BorderLayout.CENTER);


        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        bottomPanel.setBackground(BAR_DARK);
        // alt buton paneli

        JButton addButton = new JButton("+ Şarkı Ekle");
        JButton editButton = new JButton("Düzenle");
        JButton deleteButton = new JButton("Sil");
        JButton sortButton = new JButton("Süreye Göre Sırala");
        JButton sortTitleButton = new JButton("Ada Göre Sırala");
        JButton sortArtistButton = new JButton("Sanatçıya Göre Sırala");

        styleButton(addButton, new Color(16, 185, 129), BG_DARK); // yeşil
        styleButton(editButton, ACCENT, BG_DARK);
        styleButton(deleteButton, new Color(239, 68, 68), TEXT_COLOR); // kırmızı
        styleButton(sortButton, BUTTON_DARK, TEXT_COLOR);
        styleButton(sortTitleButton, BUTTON_DARK, TEXT_COLOR);
        styleButton(sortArtistButton, BUTTON_DARK, TEXT_COLOR);

        bottomPanel.add(addButton);
        bottomPanel.add(editButton);
        bottomPanel.add(deleteButton);
        bottomPanel.add(sortButton);
        bottomPanel.add(sortTitleButton);
        bottomPanel.add(sortArtistButton);
        add(bottomPanel, BorderLayout.SOUTH); // butonları alta ekledim

        addButton.addActionListener(e -> sarkiEkle());
        editButton.addActionListener(e -> sarkiDuzenle());
        deleteButton.addActionListener(e -> sarkiSil());

        sortButton.addActionListener(e -> {
            katalog.sortByDuration();
            refreshTable(); // sıralayınca tabloyu yenile
        });
        sortTitleButton.addActionListener(e -> { katalog.sortByTitle(); refreshTable(); });
        sortArtistButton.addActionListener(e -> {
            katalog.sortByArtist();
            refreshTable();
        });



        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        topPanel.setBackground(BAR_DARK); // üst arama çubuğu

        JLabel searchLabel = new JLabel("Şarkı / Sanatçı Ara:");
        searchLabel.setForeground(ACCENT);
        searchLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

        JTextField searchField = new JTextField(22);
        searchField.setBackground(BG_DARK);
        searchField.setForeground(TEXT_COLOR);
        searchField.setCaretColor(ACCENT); // imleç rengi
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(GRID_COLOR),
                new EmptyBorder(4, 8, 4, 8)
        ));
        // yazı kenara yapışmasın diye iç boşluk

        JButton searchButton = new JButton("Ara");
        JButton showAllButton = new JButton("Tümünü Göster");
        styleButton(searchButton, ACCENT, BG_DARK);
        styleButton(showAllButton, BUTTON_DARK, TEXT_COLOR);

        topPanel.add(searchLabel);
        topPanel.add(searchField);
        topPanel.add(searchButton);
        topPanel.add(showAllButton);
        add(topPanel, BorderLayout.NORTH);

        searchButton.addActionListener(e -> sarkiAra(searchField.getText())); // arama işlemi
        showAllButton.addActionListener(e -> {
            searchField.setText("");
            refreshTable();
        });
        // tümünü göster diyince kutuyu temizleyip tabloyu yeniliyo
        searchField.addActionListener(e -> sarkiAra(searchField.getText()));
        songTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {//mouse ile çift tıklama işlemi
                if (e.getClickCount() == 2 && playListener != null) {
                    int row = songTable.rowAtPoint(e.getPoint());
                    Song s = getSongAtRow(row);
                    if (s != null) playListener.accept(s);
                }
            }
        });
        refreshTable(); // açılışta tabloyu doldur
    }
    public void setOnSongDeletedListener(SongDeleteListener listener){
        this.deleteListener=listener;
    }
    public void setOnSongUpdatedListener(SongUpdateListener l) { this.updateListener = l; }
    public void setOnSongPlayListener(Consumer<Song> l) { this.playListener = l; }
    // MainFrame'in sag tik istek menusunu tabloya baglayabilmesi icin getter
    public JTable getSongTable() {
        return songTable;
    }

    // Tablodaki secili satirin gercek Song nesnesini ID uzerinden bulur (arama filtresi acikken bile dogru calisir)
    public Song getSongAtRow(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) return null;
        int id = (int) tableModel.getValueAt(row, 0);
        for (int i = 0; i < katalog.getSize(); i++) {
            if (katalog.get(i).getId() == id) return katalog.get(i);
        }
        return null;
    }
public void refreshTable(){//katalog güncellendiğinde tabloyu yenileyen metod
    tableModel.setRowCount(0);//önce eski satirlari temziliyoruz üst üste binemesini engelleriz burda
    for(int i=0;i< katalog.getSize();i++) {//katalogdaki tüm şarkıları geziyoruz
        Song s = katalog.get(i);//sıradaki şarkıyı aldık
        Object[] satir = {s.getId(), s.getTitle(), s.getArtist(), formatDuration(s.getDurationInSeconds())};//şarkının bilgilerini tek satıra dizdik
        tableModel.addRow(satir);//oluşturduğumuz satiri tabloya ekledik
    }
}

private void sarkiEkle(){
    String ad=JOptionPane.showInputDialog(this,"Şarkı Adı:");//küçük pencereyle şarkı adını aldık.
    if(ad==null||ad.trim().isEmpty() )return; //boş bıraktıysa veya iptale bastıysa çık
    String sanatci=JOptionPane.showInputDialog(this,"Sanatçı Adı:");//sanatçıyı aldık
    if(sanatci==null||sanatci.trim().isEmpty())return;

    String sureStr=JOptionPane.showInputDialog(this,"Süre (saniye):");//süreyi metin olarak aldık
    if(sureStr==null||sureStr.trim().isEmpty())return;

    try{
        int sure=Integer.parseInt(sureStr.trim());
        if(sure<=0){//0 veya eksi süre girerse uyar
            JOptionPane.showMessageDialog(this,"Süre 0'dan büyük bir sayı olmalıdır!");
            return;
        }
        int yeniId=1;//yeni şarkı için çakışmayan id üretiyoruz
        for(int i=0;i<katalog.getSize();i++){
            if(katalog.get(i).getId()>=yeniId){
                yeniId=katalog.get(i).getId()+1;
            }
        }
        ad = ad.trim().replace(";", ",");
        sanatci = sanatci.trim().replace(";", ",");
        katalog.add(new Song(yeniId, ad, sanatci, sure));//kataloğa ekledik
        refreshTable();//tabloyu güncelledik

    }
catch(NumberFormatException ex){
        JOptionPane.showMessageDialog(this,"Süre kısmına sadece sayı yazmalısın!");//harf yazarsa uyarı
}
}
private void sarkiDuzenle(){//tabloda seçili olan şarkıyı silen metod
    int seciliSatir=songTable.getSelectedRow();//hangi satıra tıklanmış baktık.
    if(seciliSatir==-1){//hiçbir satır seçilmemişse uyarı ver
        JOptionPane.showMessageDialog(this,"Lütfen düzenlemek için tablodan bir şarkı seçin!");
        return;
    }
    Song seciliSarki = getSongAtRow(seciliSatir);
    if (seciliSarki == null) return;
    int id = seciliSarki.getId();
    String eskiAd = seciliSarki.getTitle();
    String eskiSanatci = seciliSarki.getArtist();
    int eskiSure = seciliSarki.getDurationInSeconds();

    String yeniAd=JOptionPane.showInputDialog(this,"Yeni Şarkı Adı:",eskiAd);//eski adı kutuda hazır getirdik
    if(yeniAd==null||yeniAd.trim().isEmpty())return;

    String yeniSanatci=JOptionPane.showInputDialog(this,"Yeni Sanatçı:",eskiSanatci);
    if(yeniSanatci==null||yeniSanatci.trim().isEmpty())return;

    String yeniSureStr=JOptionPane.showInputDialog(this,"Yeni Süre (sn),",eskiSure);
    if(yeniSureStr==null||yeniSureStr.trim().isEmpty())return;

    try{
        int yeniSure=Integer.parseInt(yeniSureStr.trim());//sayıya çevir
        if(yeniSure<=0){
            JOptionPane.showMessageDialog(this,"Süre 0'dan büyük bir sayı olmalıdır!");
            return;
        }
        yeniAd = yeniAd.trim().replace(";", ",");
        yeniSanatci = yeniSanatci.trim().replace(";", ",");
        katalog.updateSong(id, yeniAd, yeniSanatci, yeniSure);
        if (updateListener != null) updateListener.onSongUpdated(seciliSarki);
        refreshTable();
    }
    catch (NumberFormatException ex){
        JOptionPane.showMessageDialog(this,"Süre kısmına sadece sayı yazmalısın!");
    }
}
private void sarkiSil(){//tabloda seçili olan şarkıyı silen metod
    int seciliSatir=songTable.getSelectedRow();//hangi satıra tıklanmış baktık
    if(seciliSatir==-1){
        JOptionPane.showMessageDialog(this,"Lütfen silmek için tablodan bir şarkı seçin!");
        return;

    }

    int id=(int)tableModel.getValueAt(seciliSatir,0);//seçili satirin 0.sütunundan id yi aldık
    int onay=JOptionPane.showConfirmDialog(this,"Bu şarkıyı katalogdan ve tüm listelerden silmek istediğinize emin misiniz?","Silme onayı",JOptionPane.YES_NO_OPTION);
    if(onay!=JOptionPane.YES_OPTION)return;//hayıra basarsa silmeyiz

    katalog.removeById(id);//dinamik dizisen sildik
    if(deleteListener!=null){
        deleteListener.onSongDeleted(id);
    }
    refreshTable();//tabloyu yine yenildeik
}
private void sarkiAra(String aranan){//arama kutusuna yazılan kelimeye göre  tabloyu filtreleyen metod
    tableModel.setRowCount(0);//önce tabloyu temizledik
    String kelime=aranan.trim().toLowerCase();//küçük harfle çevirip boşlukları aldık
    for(int i=0;i<katalog.getSize();i++){//tüm şarkıları geziyoruz
        Song s=katalog.get(i);
        if(s.getTitle().toLowerCase().contains(kelime)||s.getArtist().toLowerCase().contains(kelime)){
            Object[] satir = {s.getId(), s.getTitle(), s.getArtist(), formatDuration(s.getDurationInSeconds())};
            tableModel.addRow(satir);//eklenen şarkıyı tabloya ekle
        }
    }
}
    // tablo görünüm ayarları
    private void styleTable() {
        songTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        songTable.setBackground(BAR_DARK);
        songTable.setForeground(TEXT_COLOR);
        songTable.setFont(new Font("SansSerif", Font.PLAIN, 13));

        songTable.setRowHeight(28); // satır yüksekliği
        songTable.setGridColor(GRID_COLOR);
        songTable.setSelectionBackground(ACCENT);
        songTable.setSelectionForeground(BG_DARK);
        songTable.setFillsViewportHeight(true); // tablo boşsa bile alt kısım koyu kalsın


        // başlık satırı
        JTableHeader header = songTable.getTableHeader();
        header.setBackground(PANEL_DARK);
        header.setForeground(ACCENT);
        header.setFont(new Font("SansSerif", Font.BOLD, 14));
        header.setReorderingAllowed(false); // sütun yerleri değişmesin

        // id ve süre sütunlarını ortala
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        songTable.getColumnModel().getColumn(0).setCellRenderer(center);
        songTable.getColumnModel().getColumn(3).setCellRenderer(center);
        songTable.getColumnModel().getColumn(0).setMaxWidth(70); // id sütunu dar olsun
    }

    // buton stili için yardımcı metot
    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));

        btn.setFocusPainted(false); // tıklayınca çıkan odak çerçevesini kapat
        btn.setOpaque(true);
        btn.setBorderPainted(false); // kenarlık olmasın
    }
    private String formatDuration(int sec) {
        return String.format("%d:%02d", sec / 60, sec % 60);
    }
}
