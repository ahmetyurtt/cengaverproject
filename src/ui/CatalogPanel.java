package ui;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import datastructures.DynamicSongArray;
import model.Song;
public class CatalogPanel extends JPanel{//swing ile katalog ekranı oluşturmak için jpanelden miras aldık
private DynamicSongArray katalog;//verileri çekeceğimiz kendi dinamik dizimiz
private DefaultTableModel tableModel;//tablonun satır ve sütun verilerini tutan kısım burası
private JTable songTable;//ekranda gözükecek olan asıl tablo
private SongDeleteListener deleteListener;//şarkı silinince tetiklenecek dinleyici

public CatalogPanel(DynamicSongArray katalog){
    this.katalog=katalog;//dışdarıdan gelen katalogu buraya bagladık
    setLayout(new BorderLayout(10,10));//ekranı üst ve orta alt diye bölmek için borderlayout kullandık
    String[] sutunlar={"ID","Şarkı Adı","Sanatçı","Süre(sn)"};//tablonun başlıkları
    // hucrelere cift tiklayip el ile bozulmasini engelliyoruz (ClassCastException onlemi)
    tableModel = new DefaultTableModel(sutunlar, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false; // tabloda dogrudan duzenleme kapali
        }
    };
    songTable=new JTable(tableModel);//modeli tabloya bağlıyoruz
   add(new JScrollPane(songTable),BorderLayout.CENTER);//Şarkı sayisi artınca kaydırma çubuğu çıksın diye scrollpane içine koyup ortaya yerleştirdik

    JPanel bottomPanel=new JPanel(new FlowLayout());//butonlari yan yana dizmek için alt panel açtık
    JButton addButton=new JButton("Şarkı Ekle");//ekleme butonu
    JButton  editButton =new JButton("Düzenle");
    JButton deleteButton =new JButton("Sil");//silme butonu
    JButton sortButton = new JButton("Süreye Göre Sırala"); // sureye gore quicksort
    JButton sortTitleButton = new JButton("Ada Göre Sırala"); // ada gore A-Z quicksort
    JButton sortArtistButton = new JButton("Sanatçıya Göre Sırala"); // sanatciya gore A-Z quicksort

    bottomPanel.add(addButton);
    bottomPanel.add(editButton);
    bottomPanel.add(deleteButton);
    bottomPanel.add(sortButton);
    bottomPanel.add(sortTitleButton);
    bottomPanel.add(sortArtistButton);
    add(bottomPanel, BorderLayout.SOUTH);

    addButton.addActionListener(e -> sarkiEkle());
    editButton.addActionListener(e -> sarkiDuzenle());
    deleteButton.addActionListener(e -> sarkiSil());
    sortButton.addActionListener(e -> {
        katalog.sortByDuration();
        refreshTable();
    });
    sortTitleButton.addActionListener(e -> { // ada gore sirala butonu
        katalog.sortByTitle();
        refreshTable();
    });
    sortArtistButton.addActionListener(e -> { // sanatciya gore sirala butonu
        katalog.sortByArtist();
        refreshTable();
    });

    JPanel topPanel=new JPanel(new FlowLayout(FlowLayout.LEFT));//arama kutusu için üst panel açtık
    JTextField searchField=new JTextField(20);//20 karakterlik arama kutusu oluşturduk
    JButton searchButton=new JButton("Ara");//arama butonu
    JButton showAllButton=new JButton("Tümünü Göster");//aramayı temizleme butonu
    topPanel.add(new JLabel("Şarkı / Sanatçı Ara:"));//kutunun yanına yazı koyduk
    topPanel.add(searchField);
    topPanel.add(searchButton);
    topPanel.add(showAllButton);
    add(topPanel,BorderLayout.NORTH);

    searchButton.addActionListener(e->sarkiAra(searchField.getText()));
    showAllButton.addActionListener(e->{
        searchField.setText("");
        refreshTable();
    });
    refreshTable();
}
    public void setOnSongDeletedListener(SongDeleteListener listener){
        this.deleteListener=listener;
    }
    // MainFrame'in sag tik istek menusunu tabloya baglayabilmesi icin getter
    public JTable getSongTable() {
        return songTable;
    }

    // Tablodaki secili satirin gercek Song nesnesini ID uzerinden bulur (arama filtresi acikken bile dogru calisir)
    public Song getSongAtRow(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) return null;
        int id = (int) tableModel.getValueAt(row, 0); // satirin 0. sutunundaki ID
        return katalog.binarySearchById(id); // ID ile katalogdan gercek Song nesnesini getir
    }
public void refreshTable(){//katalog güncellendiğinde tabloyu yenileyen metod
    tableModel.setRowCount(0);//önce eski satirlari temziliyoruz üst üste binemesini engelleriz burda
    for(int i=0;i< katalog.getSize();i++) {//katalogdaki tüm şarkıları geziyoruz
        Song s = katalog.get(i);//sıradaki şarkıyı aldık
        Object[] satir = {s.getId(), s.getTitle(), s.getArtist(), s.getDurationInSeconds()};//şarkının bilgilerini tek satıra dizdik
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
        katalog.add(new Song(yeniId,ad.trim(),sanatci.trim(),sure));//kataloğa ekledik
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
    int id=(int)tableModel.getValueAt(seciliSatir,0);//id'yi aldık
    String eskiAd=(String)tableModel.getValueAt(seciliSatir,1);
    String eskiSanatci=(String)tableModel.getValueAt(seciliSatir,2);
    int eskiSure=(int)tableModel.getValueAt(seciliSatir,3);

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
        katalog.updateSong(id,yeniAd.trim(),yeniSanatci.trim(),yeniSure);//dizide güncelle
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
            Object[] satir={s.getId(),s.getTitle(),s.getArtist(),s.getDurationInSeconds()};
            tableModel.addRow(satir);//eklenen şarkıyı tabloya ekle
        }
    }
}
}
