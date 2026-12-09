package playlist;

import model.Song;
import datastructures.DynamicSongArray;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class PlaylistPanel extends JPanel {
    private DynamicSongArray catalog;
    private PlaylistManager manager;
    private DefaultListModel<String> playlistListModel;
    private JList<String> playlistJList;

    private DefaultTableModel songTableModel;
    private JTable songTable;
    private Song[] currentSongs; // sağdaki tabloda gösterilen şarkılar
    private BiConsumer<DoublyLinkedPlaylist, Song> songPlayListener;
    private Consumer<DoublyLinkedPlaylist> playlistDeletedListener;

    public void setOnSongPlayListener(BiConsumer<DoublyLinkedPlaylist, Song> l) {
        this.songPlayListener = l;
    }

    public void setOnPlaylistDeletedListener(Consumer<DoublyLinkedPlaylist> l) {
        this.playlistDeletedListener = l;
    }

    //mainframe deki renkler ile uyum
    private final Color bgDark = new Color(11,16,31);
    private final Color panelDark = new Color(21,29,51);
    private final Color textColor = new Color(241,245,249);
    private final Color accentColor = new Color(56,189,248);

    public PlaylistPanel(PlaylistManager manager){
        this(manager,null);
    }

    public PlaylistPanel(PlaylistManager manager,DynamicSongArray catalog){
        this.manager = manager;
        this.catalog = catalog;
        this.currentSongs = new Song[0];

        setLayout(new BorderLayout(10,10));
        setBackground(bgDark);
        setBorder(BorderFactory.createEmptyBorder(12,12,12,12));

        //sol panel yani çalma listeleri:
        JPanel leftPanel = new JPanel(new BorderLayout(10,10));
        leftPanel.setBackground(panelDark);
        leftPanel.setPreferredSize(new Dimension(230,0));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        //sol ust baslik
        JLabel leftTitle = new JLabel("Çalma Listeleri");
        leftTitle.setForeground(accentColor);
        leftTitle.setFont(new Font("SansSerif",Font.BOLD,16));
        leftPanel.add(leftTitle, BorderLayout.NORTH);
        //panelin üstüne yerleştirdik

        //çalma listelerini göstericez
        playlistListModel = new DefaultListModel<>();
        playlistJList = new JList<>(playlistListModel);
        playlistJList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); //ayno anda 1 liste
        playlistJList.setBackground(bgDark);
        playlistJList.setForeground(textColor);
        playlistJList.setFont(new Font("SansSerif",Font.PLAIN,14));

        JScrollPane leftScroll = new JScrollPane(playlistJList);
        leftScroll.getViewport().setBackground(bgDark);
        leftScroll.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85)));
        leftPanel.add(leftScroll, BorderLayout.CENTER);

        //sol alt butonlar
        JPanel leftButtons = new JPanel(new GridLayout(1,2,6,0));
        leftButtons.setBackground(panelDark);
        JButton btnAddList = createButton("+ Liste",accentColor,bgDark);
        JButton btnRemoveList = createButton("Sil",new Color(239,68,68),textColor);
        leftButtons.add(btnAddList);
        leftButtons.add(btnRemoveList);
        leftPanel.add(leftButtons,BorderLayout.SOUTH);
        //panelin altına koyduk

        //sağ panel = seçili listenin şarkıları
        JPanel rightPanel = new JPanel(new BorderLayout(8,8));
        rightPanel.setBackground(panelDark);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        //sağ ust baslik
        JLabel rightTitle = new JLabel("Liste Şarkıları");
        rightTitle.setForeground(accentColor);
        rightTitle.setFont(new Font("SansSerif",Font.BOLD, 16));
        rightPanel.add(rightTitle, BorderLayout.NORTH);

        //tablo sutun basliklari
        String[] columns = {"Sıra", "Şarkı Adı", "Sanatçı", "Süre"};
        //çift tıklaınca bozulmasın diye aşağıdaki
        songTableModel = new DefaultTableModel(columns,0){
            @Override
            public boolean isCellEditable(int row, int column){
                return false;
            }
        };

        songTable = new JTable(songTableModel);
        songTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        songTable.setRowHeight(28);
        songTable.setBackground(new Color(15, 23, 42));
        songTable.setForeground(textColor);
        songTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        songTable.setGridColor(new Color(51, 65, 85));
        songTable.setSelectionBackground(accentColor);
        songTable.setSelectionForeground(bgDark);
        songTable.setFillsViewportHeight(true);

        JTableHeader header = songTable.getTableHeader();
        header.setBackground(panelDark);
        header.setForeground(accentColor);
        header.setFont(new Font("SansSerif", Font.BOLD, 14));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        songTable.getColumnModel().getColumn(0).setCellRenderer(center);
        songTable.getColumnModel().getColumn(3).setCellRenderer(center);
        songTable.getColumnModel().getColumn(0).setMaxWidth(70);

        JScrollPane songScroll = new JScrollPane(songTable);
        songScroll.getViewport().setBackground(bgDark);
        songScroll.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85)));
        rightPanel.add(songScroll, BorderLayout.CENTER);

        songTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && songPlayListener != null) {
                    int row = songTable.rowAtPoint(e.getPoint());
                    DoublyLinkedPlaylist secili = getSelectedPlaylist();
                    if (secili != null && row >= 0 && row < currentSongs.length) {
                        songPlayListener.accept(secili, currentSongs[row]);
                    }
                }
            }
        });

        //sağ alt butonlar
        JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.CENTER,10,5));
        rightButtons.setBackground(panelDark);
        JButton btnMoveUp = createButton("↑ Yukarı Taşı",accentColor,bgDark);
        JButton btnMoveDown = createButton("↓ Aşağı Taşı",accentColor,bgDark);
        JButton btnAddSong = createButton("+ Şarkı Ekle",new Color(16,185,129),bgDark);
        JButton btnRemoveSong = createButton("- Şarkı Çıkar",new Color(239,68,68),textColor);
        rightButtons.add(btnMoveUp);
        rightButtons.add(btnMoveDown);
        rightButtons.add(btnAddSong);
        rightButtons.add(btnRemoveSong);
        rightPanel.add(rightButtons, BorderLayout.SOUTH);

        // sol sağ paneller ana panele yerleştiriliyor
        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);

        //tıklamaları butonlara bağlama

        //başka .alma listesine basınca yenilenme
        playlistJList.addListSelectionListener(e ->{
            if (!e.getValueIsAdjusting()) {
                refreshSongTable();
            }
        });

        // liste oluşturma
        btnAddList.addActionListener(e ->{
            String yeniAd = JOptionPane.showInputDialog(this,"Yeni çalma listesinin adı:");
            if (yeniAd != null && !yeniAd.trim().isEmpty()){
                //boş değilse yada iptale basılmadıysa
                if (manager.findPlaylistByName(yeniAd.trim()) != null){
                    JOptionPane.showMessageDialog(this,"Bu isimde bir liste zaten var!");
                    return;
                }
                manager.addPlaylist(new DoublyLinkedPlaylist(yeniAd.trim()));
                //yeni liste eklendi
                refreshPlaylistList(); //ekranı guncelledik playlist gozukuo
                playlistJList.setSelectedIndex(manager.getSize()-1);
                //liste otomatik açılır

            }
        });

        //sil e basınca önce onay,sonra silme
        btnRemoveList.addActionListener(e ->{
            String seciliAd = playlistJList.getSelectedValue();
            if (seciliAd == null){
                JOptionPane.showMessageDialog(this,"Önce çalma listesi seç!");
                return;
            }
            int onay = JOptionPane.showConfirmDialog(
                    this,
                    "\"" + seciliAd + "\" listesini silmek istiyor musun?",
                    "Liste Sil",
                    JOptionPane.YES_NO_OPTION
            );
            if (onay == JOptionPane.YES_OPTION){
                DoublyLinkedPlaylist silinen = manager.findPlaylistByName(seciliAd);
                manager.removePlaylist(seciliAd);
                if (playlistDeletedListener != null && silinen != null) {
                    playlistDeletedListener.accept(silinen);
                }
                refreshPlaylistList();
                if (manager.getSize() > 0) playlistJList.setSelectedIndex(0);
                refreshSongTable();
            }
        });

        //yukarı taşıma
        btnMoveUp.addActionListener(e->{
            DoublyLinkedPlaylist seciliListe = getSelectedPlaylist();
            int seciliSatir = songTable.getSelectedRow();
            //seçili satır indeksi aldık
            if (seciliListe == null || seciliSatir <= 0){
                return;
            }
            seciliListe.moveUp(currentSongs[seciliSatir]);
            //prev nextler vs değişti
            refreshSongTable();
            //seçili şarkıda yanan maviliği yukarı taşıyoruz
            songTable.setRowSelectionInterval(seciliSatir-1,seciliSatir-1);
        });

        //aşağı taşı
        btnMoveDown.addActionListener(e ->{
            DoublyLinkedPlaylist seciliListe = getSelectedPlaylist();
            int seciliSatir = songTable.getSelectedRow();

            if (seciliListe == null || seciliSatir < 0 || seciliSatir >= currentSongs.length -1){
                return;
            }
            seciliListe.moveDown(currentSongs[seciliSatir]);
            //kaydirildi ve yenilendi ekran
            refreshSongTable();
            //maviliği aaşağı taşıma
            songTable.setRowSelectionInterval(seciliSatir + 1,seciliSatir +1);

        });

        //sarki ekle
        btnAddSong.addActionListener(e ->{
            DoublyLinkedPlaylist seciliListe = getSelectedPlaylist();
            if (seciliListe == null){
                JOptionPane.showMessageDialog(this,"Önce çalma listesi seç!");
                return;
            }

            if (catalog == null || catalog.getSize() == 0){
                JOptionPane.showMessageDialog(this,"Katalogda şarkı yok!");
                return;
            }

            Song[] katalogSarkilari = new Song[catalog.getSize()];
            for (int i = 0;i < catalog.getSize(); i++){
                katalogSarkilari[i] = catalog.get(i);
            }

            Song secilen = (Song) JOptionPane.showInputDialog(
                    this,
                    "Listeye eklenecek şarkıyı katalogdan seçin:",
                    "Katalogdan Şarkı Ekle",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    katalogSarkilari,
                    katalogSarkilari[0]
            );

            if (secilen != null){
                if (seciliListe.containsSong(secilen)){
                    JOptionPane.showMessageDialog(this,"Bu şarkı zaten listede mevcut!");
                    return;
                }
                seciliListe.addLast(secilen);
                refreshSongTable();
            }
        });

        //şarkı sil
        btnRemoveSong.addActionListener(e ->{
            DoublyLinkedPlaylist seciliListe = getSelectedPlaylist();
            int seciliSatir = songTable.getSelectedRow();
            if (seciliListe == null || seciliSatir < 0){
                JOptionPane.showMessageDialog(this,"Önce şarkı seçiniz!");
                return;
            }
            seciliListe.removeSong(currentSongs[seciliSatir]);
            // tum bagli liste islemleri yapıldı
            refreshSongTable();

        });

        refreshPlaylistList();
        if (manager.getSize() > 0) playlistJList.setSelectedIndex(0);

    }

    //tum butonlar aynı tarz
    private JButton createButton(String text,Color bg,Color fg){
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("SansSerif", Font.BOLD,12));
        btn.setFocusPainted(false); //odak çerçevesi gizlendi
        btn.setOpaque(true); // buton arka plan renginin düzgün gözükmesi için
        btn.setBorderPainted(false); //varsayılan gri buton kaldırılır
        return btn;
    }

    //seçilen playlisti bulur
    public DoublyLinkedPlaylist getSelectedPlaylist(){
        String seciliAd = playlistJList.getSelectedValue();
        if (seciliAd == null){
            return null;
        }
        return manager.findPlaylistByName(seciliAd);
    }

    //playlist sekmesini yeniler
    public void refreshPlaylistList(){
        playlistListModel.clear();
        for (int i = 0;i < manager.getSize();i++){
            playlistListModel.addElement(manager.getPlaylist(i).getName());
        }
    }

    //açık çalma listesindeki şarkıları yeniler
    public void refreshSongTable(){
        songTableModel.setRowCount(0); //sıfırlama
        DoublyLinkedPlaylist seciliListe = getSelectedPlaylist();
        if (seciliListe == null){
            currentSongs = new Song[0];
            return;
        }//0 sarkılı playlist
        currentSongs = seciliListe.getAllSongs();
        //bagli listeyi normal listeye aktardık
        for (int i = 0;i < currentSongs.length;i++){
            Song s = currentSongs[i];
            int sec = s.getDurationInSeconds();
            String sure = String.format("%d:%02d", sec / 60, sec % 60);
            songTableModel.addRow(new Object[]{
                    i + 1,
                    s.getTitle(),
                    s.getArtist(),
                    sure
            });
        }

    }
}