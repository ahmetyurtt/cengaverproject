import datastructures.DynamicSongArray;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import model.Song;
import playlist.DoublyLinkedPlaylist;
import playlist.PlaylistManager;
import playlist.PlaylistPanel;
import ui.CatalogPanel;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

// Yunus - Uygulamanın Ana Swing Ekranı ve modül entegrasyonu
public class MainFrame extends JFrame {

    private SongHistoryStack songHistoryStack;
    private DefaultTableModel historyTableModel;
    private JLabel historyCountLabel;
    private JLabel nowPlayingLabel;
    private Song currentSong;
    private DoublyLinkedPlaylist playlist;
    private PlaylistManager playlistManager;
    private DynamicSongArray catalog;
    private MusicPlayer musicPlayer;
    private int testSongCounter = 1;

    public MainFrame() {
       songHistoryStack = new SongHistoryStack();
        catalog = new DynamicSongArray();
        playlistManager = new PlaylistManager();

         String[] historyCols = {"Sıra", "Şarkı Adı", "Sanatçı", "Süre"};
        historyTableModel = new DefaultTableModel(historyCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // tabloda elle düzenlemeyi kapat
            }
        };

        FileManager.loadCatalog(catalog);
        FileManager.loadPlaylists(playlistManager);
        FileManager.loadHistory(songHistoryStack);

        // eger dosyadan liste gelmediyse Varsayilan listeyi manager'a ekle ki ekranda gorunsun
        if (playlistManager.getSize() == 0) {
            playlist = new DoublyLinkedPlaylist("Varsayılan");
            playlistManager.addPlaylist(playlist);
        } else {
            playlist = playlistManager.getPlaylist(0); // dosyadan gelen ilk listeyi sec
        }
        musicPlayer = new MusicPlayer(playlist);
        

        // Pencere çarpısına basılınca dinleme geçmişini txt dosyasına kaydet
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                FileManager.saveHistory(songHistoryStack);
                FileManager.saveCatalog(catalog);
                FileManager.savePlaylists(playlistManager);
            }
        });

        setTitle("CENGaverler Müzik Uygulaması");
        setLayout(new BorderLayout());
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Koyu tema renk paleti
        Color bgDark = new Color(11, 16, 31);
        Color panelDark = new Color(21, 29, 51);
        Color textColor = new Color(241, 245, 249);
        Color accentColor = new Color(56, 189, 248);

        getContentPane().setBackground(bgDark);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(panelDark);
        tabbedPane.setForeground(textColor);
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 14));


        // Ekran Panelleri
        CatalogPanel catalogPanel = new CatalogPanel(catalog);
        PlaylistPanel playlistPanel = new PlaylistPanel(playlistManager, catalog); 
        RequestQueuePanel queuePanel = new RequestQueuePanel(musicPlayer);
        JPanel historyPanel = createHistoryPanel(panelDark, textColor, accentColor);

        queuePanel.attachRequestMenu(catalogPanel.getSongTable(), row -> catalogPanel.getSongAtRow(row));

        
        queuePanel.setOnSongPlayedListener(() -> {
            if (currentSong != null) {
                songHistoryStack.push(currentSong);
            }
            currentSong = musicPlayer.getCurrentSong();
            if (currentSong != null) {
                nowPlayingLabel.setText("  Şu An Çalan: " + currentSong.toString());
            }
            refreshHistoryList();
        });

        catalogPanel.setOnSongDeletedListener(deletedSongId -> {
            playlistManager.removeSongFromAllPlaylists(deletedSongId);
            musicPlayer.cancelRequest(deletedSongId);
            songHistoryStack.removeById(deletedSongId);

            playlistPanel.refreshSongTable();
            queuePanel.refresh();
            refreshHistoryList();

            // çalınan şarkı şarkı silindiyse  atlamadan sıradakine geç
            if (currentSong != null && currentSong.getId() == deletedSongId) {
                Song nextAvailable;
                if (musicPlayer.getRequests().length > 0) {
                    nextAvailable = musicPlayer.playNext();
                } else if (playlist.getCurrentSong() != null) {
                    nextAvailable = playlist.getCurrentSong();
                } else {
                    nextAvailable = musicPlayer.playNext();
                }
                onSongDeleted(currentSong, nextAvailable);
                queuePanel.refresh();
            }
        });

        tabbedPane.addTab("Şarkı Kataloğu", catalogPanel);
        tabbedPane.addTab("Çalma Listeleri", playlistPanel);
        tabbedPane.addTab("İstek Kuyruğu", queuePanel);
        tabbedPane.addTab("Dinleme Geçmişi", historyPanel);

        add(tabbedPane, BorderLayout.CENTER);

        // Alt oynatma paneli
        JPanel playerPanel = new JPanel(new BorderLayout());
        playerPanel.setBackground(new Color(15, 23, 42));

        nowPlayingLabel = new JLabel("  Şu An Çalan: Henüz Şarkı Seçilmedi");
        nowPlayingLabel.setForeground(accentColor);
        nowPlayingLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        playerPanel.add(nowPlayingLabel, BorderLayout.WEST);

        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        controlsPanel.setBackground(new Color(15, 23, 42));

        JButton btnPrev = new JButton("<-- Önceki");
        JButton btnPlay = new JButton("|> Oynat");
        JButton btnNext = new JButton("Sonraki -->");

        styleButton(btnPrev, panelDark, textColor);
        styleButton(btnPlay, accentColor, bgDark);
        styleButton(btnNext, panelDark, textColor);

        controlsPanel.add(btnPrev);
        controlsPanel.add(btnPlay);
        controlsPanel.add(btnNext);
        playerPanel.add(controlsPanel, BorderLayout.CENTER);

        // Önceki şarkı (Stack pop)
        btnPrev.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Song previousSong = songHistoryStack.pop();
                if (previousSong != null) {
                    currentSong = previousSong;
                    nowPlayingLabel.setText("  Şu An Çalan: " + currentSong.toString());
                    refreshHistoryList();
                } else {
                    JOptionPane.showMessageDialog(MainFrame.this, "Dinleme geçmişi boş!", "Uyarı", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

         // Oynat / Duraklat butonu (hic sarki calmiyorsa ilk sarkiyi baslatir)
        btnPlay.addActionListener(e -> {
            if (currentSong == null) {
                DoublyLinkedPlaylist secili = playlistPanel.getSelectedPlaylist();
                if (secili != null) {
                    playlist = secili;
                    musicPlayer.setPlaylist(secili);
                }
                Song ilkSarki = musicPlayer.playNext();
                if (ilkSarki != null) {
                    currentSong = ilkSarki;
                    nowPlayingLabel.setText("  Şu An Çalan: " + currentSong.toString());
                    btnPlay.setText("Duraklat");
                    queuePanel.refresh();
                } else {
                    nowPlayingLabel.setText("  Çalma Listesi Boş");
                    JOptionPane.showMessageDialog(MainFrame.this, "Çalma listesi ve istek kuyruğu boş!", "Uyarı", JOptionPane.INFORMATION_MESSAGE);
                }
                return;
            }
            if (btnPlay.getText().toLowerCase().contains("oynat")) {
                btnPlay.setText("Duraklat");
            } else {
                btnPlay.setText("|> Oynat");
            }
        });

        // Sonraki sarki (once kuyruk, kuyruk bitince secili calma listesi; eski sarki stack'e gider)
        btnNext.addActionListener(e -> {
            DoublyLinkedPlaylist secili = playlistPanel.getSelectedPlaylist();
            if (secili != null) {
                playlist = secili;
                musicPlayer.setPlaylist(secili);
            }
            if (currentSong != null) {
                songHistoryStack.push(currentSong);
            }
            Song nextSong = musicPlayer.playNext();
            if (nextSong != null) {
                currentSong = nextSong;
                nowPlayingLabel.setText("  Şu An Çalan: " + currentSong.toString());
            } else {
                currentSong = null;
                nowPlayingLabel.setText("  Çalma Listesi Boş");
                JOptionPane.showMessageDialog(MainFrame.this, "Çalınacak şarkı kalmadı!", "Bilgi", JOptionPane.INFORMATION_MESSAGE);
            }
            queuePanel.refresh();
            refreshHistoryList();
        });

        add(playerPanel, BorderLayout.SOUTH);

        refreshHistoryList();
        setVisible(true);
    }

       private JPanel createHistoryPanel(Color bgColor, Color textColor, Color accentColor) {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(bgColor);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18)); // kenarlardan ferah boşluk

        // Üst başlık çubuğu: solda başlık, sağda toplam şarkı sayısı
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(bgColor);

        JLabel title = new JLabel("Dinleme Geçmişi (En Son Çalan En Üstte)");
        title.setForeground(accentColor);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        headerPanel.add(title, BorderLayout.WEST);

        historyCountLabel = new JLabel("Toplam: 0 şarkı");
        historyCountLabel.setForeground(new Color(148, 163, 184));
        historyCountLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        headerPanel.add(historyCountLabel, BorderLayout.EAST);

        panel.add(headerPanel, BorderLayout.NORTH);

        // Sütunlu tablo ayarları
        JTable historyTable = new JTable(historyTableModel);
        historyTable.setBackground(new Color(15, 23, 42));
        historyTable.setForeground(textColor);
        historyTable.setFont(new Font("SansSerif", Font.PLAIN, 14));
        historyTable.setRowHeight(34);
        historyTable.setShowVerticalLines(false);
        historyTable.setShowHorizontalLines(true);
        historyTable.setGridColor(new Color(38, 52, 82));
        historyTable.setSelectionBackground(new Color(30, 58, 138));
        historyTable.setSelectionForeground(Color.WHITE);
        historyTable.setFillsViewportHeight(true);

        // Tablo başlığı (Sıra, Şarkı Adı, Sanatçı, Süre) stili
        JTableHeader header = historyTable.getTableHeader();
        header.setBackground(new Color(11, 16, 31));
        header.setForeground(accentColor);
        header.setFont(new Font("SansSerif", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(0, 38));
        header.setReorderingAllowed(false);

        // Sıra ve Süre sütunlarını daraltıp ortala
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        historyTable.getColumnModel().getColumn(0).setMaxWidth(70);
        historyTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        historyTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);

        historyTable.getColumnModel().getColumn(3).setMaxWidth(100);
        historyTable.getColumnModel().getColumn(3).setPreferredWidth(85);
        historyTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(38, 52, 82)));
        scrollPane.getViewport().setBackground(new Color(15, 23, 42));

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private void refreshHistoryList() {
        historyTableModel.setRowCount(0);
        StackNode current = songHistoryStack.getTop();
        int index = 1;
        while (current != null) {
            if (current.song != null) {
                int sec = current.song.getDurationInSeconds();
                String sure = String.format("%d:%02d", sec / 60, sec % 60); // örn: 2:44
                historyTableModel.addRow(new Object[]{
                    index,
                    current.song.getTitle(),
                    current.song.getArtist(),
                    sure
                });
                index++;
            }
            current = current.next;
        }
        if (historyCountLabel != null) {
            historyCountLabel.setText("Toplam: " + (index - 1) + " şarkı");
        }
    }

    private void styleButton(JButton btn, Color bgColor, Color fgColor) {
        btn.setBackground(bgColor);
        btn.setForeground(fgColor);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
    }

   

    // Çalan şarkı silinirse program çökmeden sıradakine geçen metot
    public void onSongDeleted(Song deletedSong, Song nextAvailableSong) {
        if (currentSong != null && deletedSong != null && currentSong.getId() == deletedSong.getId()) {
            if (nextAvailableSong != null) {
                currentSong = nextAvailableSong;
                nowPlayingLabel.setText("  Şu An Çalan: " + currentSong.toString());
            } else {
                currentSong = null;
                nowPlayingLabel.setText("Çalma Listesi boş");
                JOptionPane.showMessageDialog(this, "Çalma listesi boş", "Hata bilgisi", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        new MainFrame();
    }
}