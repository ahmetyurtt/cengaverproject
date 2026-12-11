import datastructures.DynamicSongArray;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import model.Song;
import playlist.DoublyLinkedPlaylist;
import playlist.PlaylistManager;

// Dinleme geçmişi, çalma listeleri ve şarkı kataloğu için dosya kayıt/okuma sınıfı
public class FileManager {

    private static final String HISTORY_FILE = "gecmis_sarki_listesi.txt";
    private static final String PLAYLIST_FILE = "calma_listeleri_listesi.txt";
    private static final String CATALOG_FILE = "sarki_katalogu.txt";

    // Yığın (stack) deki verileri dosyaya kaydeden kod
    public static void saveHistory(SongHistoryStack stack) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(HISTORY_FILE))) {
            StackNode current = stack.getTop();
            while (current != null) {
                Song s = current.song;
                writer.write(s.getId() + ";" + s.getTitle() + ";" + s.getArtist() + ";" + s.getDurationInSeconds());
                writer.newLine();
                current = current.next;
            }
        } catch (IOException e) {
            System.out.println("Geçmiş kaydederken bir sorun oldu :( " + e.getMessage());
        }
    }

    // Program açılınca önceden kaydedilen geçmişi tekrardan uygulamaya yükleyen kod
    public static void loadHistory(SongHistoryStack stack) {
        File file = new File(HISTORY_FILE);
        if (!file.exists()) {
            return;
        }
        //geçmişin doğru sırada olması için tepmstack kullanıldı
       SongHistoryStack tempStack=new SongHistoryStack();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length == 4) {
                    int id = Integer.parseInt(parts[0].trim());
                    String title = parts[1].trim();
                    String artist = parts[2].trim();
                    int duration = Integer.parseInt(parts[3].trim());
                    tempStack.push(new Song(id,title,artist,duration));
                }
            }
            while(!tempStack.isEmpty()){
                stack.push(tempStack.pop());
            }
        } catch (Exception e) {
            System.out.println("Geçmiş okurken hata oldu: " + e.getMessage());
        }
    }

      // Calma listesi verilerini txt dosyasina kaydeden kod
    public static void savePlaylists(PlaylistManager manager) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(PLAYLIST_FILE))) {
            for (int i = 0; i < manager.getSize(); i++) {
                DoublyLinkedPlaylist playlist = manager.getPlaylist(i);
                writer.write("PLAYLIST;" + playlist.getName()); // okuma ile birebir ayni etiket
                writer.newLine();

                Song[] songs = playlist.getAllSongs();
                for (int j = 0; j < songs.length; j++) {
                    Song s = songs[j];
                    writer.write("SONG;" + s.getId() + ";" + s.getTitle() + ";" + s.getArtist() + ";" + s.getDurationInSeconds());
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("Çalma listesi kaydederken bir sorun oldu: " + e.getMessage());
        }
    }

    // Calma listesi txt dosyasini okuyup PlaylistManager'a yukleyen kod
    public static void loadPlaylists(PlaylistManager manager) {
        File file = new File(PLAYLIST_FILE);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            DoublyLinkedPlaylist currentPlaylist = null;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) { // bos satirlari atla (unlem kaldirildi!)
                    continue;
                }

                if (line.startsWith("PLAYLIST;")) {
                    String playlistName = line.substring("PLAYLIST;".length()).trim(); // Ingilizce I ile dogru uzunluk
                    currentPlaylist = new DoublyLinkedPlaylist(playlistName);
                    manager.addPlaylist(currentPlaylist);
                } else if (line.startsWith("SONG;") && currentPlaylist != null) {
                    String[] parts = line.split(";");
                    if (parts.length == 5) {
                        int id = Integer.parseInt(parts[1].trim()); // ID 1. sutunda (4 degil!)
                        String title = parts[2].trim();
                        String artist = parts[3].trim();
                        int duration = Integer.parseInt(parts[4].trim());
                        currentPlaylist.addLast(new Song(id, title, artist, duration));
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Çalma listesi okuma hatası: " + e.getMessage());
        }
    }

    // Şarkı kataloğu şarkılarını txt dosyasına kaydeden kod
    public static void saveCatalog(DynamicSongArray catalog) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CATALOG_FILE))) {
            for (int i=0;i<catalog.getSize();i++) {
                Song s=catalog.get(i);
                writer.write(s.getId() + ";" + s.getTitle() + ";" + s.getArtist() + ";" + s.getDurationInSeconds());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Katalog kaydederken bir sorun oldu: " + e.getMessage());
        }
    }

    // Şarkı kataloğu txt dosyasını okuyup Song listesi döndüren kod
    public static void loadCatalog(DynamicSongArray catalog) {
       
        File file = new File(CATALOG_FILE);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length == 4) {
                    int id = Integer.parseInt(parts[0].trim());
                    String title = parts[1].trim();
                    String artist = parts[2].trim();
                    int duration = Integer.parseInt(parts[3].trim());
                   catalog.add(new Song(id,title,artist,duration));
                }
            }
        } catch (Exception e) {
            System.out.println("Katalog okuma hatası: " + e.getMessage());
        }
      
    }
}