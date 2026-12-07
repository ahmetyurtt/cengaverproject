import datastructures.DynamicSongArray;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.DefaultListModel;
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

// Yunus - Uygulamanın Ana Swing Ekranı ve modül entegrasyonu
public class MainFrame extends JFrame {

    private SongHistoryStack songHistoryStack;
    private DefaultListModel<String> historyListModel;
    private JLabel nowPlayingLabel;
    private Song currentSong;
    private DoublyLinkedPlaylist playlist;
    private PlaylistManager playlistManager;
    private DynamicSongArray catalog;
    private MusicPlayer musicPlayer;
    private int testSongCounter = 1;

    public MainFrame() {
        songHistoryStack = new SongHistoryStack();
        historyListModel = new DefaultListModel<>();
        catalog = new DynamicSongArray();
        playlistManager = new PlaylistManager();
        playlist = new DoublyLinkedPlaylist("Varsayilan");
        musicPlayer = new MusicPlayer(playlist);

        FileManager.loadCatalog(catalog);
        FileManager.loadPlaylists(playlistManager); 
        FileManager.loadHistory(songHistoryStack);
        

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
        PlaylistPanel playlistPanel = new PlaylistPanel(playlistManager);
        RequestQueuePanel queuePanel = new RequestQueuePanel(musicPlayer);
        JPanel historyPanel = createHistoryPanel(panelDark, textColor, accentColor);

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

        // Oynat / Duraklat metin geçişi
        btnPlay.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (btnPlay.getText().toLowerCase().contains("oynat")) {
                    btnPlay.setText("Duraklat");
                } else {
                    btnPlay.setText("|> Oynat");
                }
            }
        });

        // Sonraki şarkı (mevcut şarkıyı stack'e push eder)
        btnNext.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (currentSong != null) {
                    songHistoryStack.push(currentSong);
                }
                Song nextSong = musicPlayer.playNext();
                if (nextSong != null) {
                    currentSong = nextSong;
                } else {
                    currentSong = new Song(testSongCounter, "Örnek Şarkı " + testSongCounter, "Cengaverler", 164);
                    testSongCounter++;
                }
                nowPlayingLabel.setText("  Şu An Çalan: " + currentSong.toString());
                refreshHistoryList();
            }
        });

        add(playerPanel, BorderLayout.SOUTH);

        refreshHistoryList();
        setVisible(true);
    }

    private JPanel createHistoryPanel(Color bgColor, Color textColor, Color accentColor) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(bgColor);

        JLabel title = new JLabel("Dinleme Geçmişi (LIFO)", SwingConstants.CENTER);
        title.setForeground(accentColor);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        panel.add(title, BorderLayout.NORTH);

        JList<String> historyJList = new JList<>(historyListModel);
        historyJList.setBackground(new Color(15, 23, 42));
        historyJList.setForeground(textColor);
        historyJList.setFont(new Font("SansSerif", Font.PLAIN, 15));

        panel.add(new JScrollPane(historyJList), BorderLayout.CENTER);
        return panel;
    }

    private void styleButton(JButton btn, Color bgColor, Color fgColor) {
        btn.setBackground(bgColor);
        btn.setForeground(fgColor);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
    }

    private void refreshHistoryList() {
        historyListModel.clear();
        StackNode current = songHistoryStack.getTop();
        int index = 1;
        while (current != null) {
            historyListModel.addElement(index + ". " + current.song.toString());
            current = current.next;
            index++;
        }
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