import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.Song;

// Yunus - Dinleme geçmişi, çalma listeleri ve şarkı kataloğu için dosya kayıt/okuma sınıfı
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

        List<Song> tempList = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length == 4) {
                    int id = Integer.parseInt(parts[0].trim());
                    String title = parts[1].trim();
                    String artist = parts[2].trim();
                    int duration = Integer.parseInt(parts[3].trim());
                    tempList.add(new Song(id, title, artist, duration));
                }
            }
            for (int i = tempList.size() - 1; i >= 0; i--) {
                stack.push(tempList.get(i));
            }
        } catch (Exception e) {
            System.out.println("Geçmiş okuma hatası: " + e.getMessage());
        }
    }

    // Çalma listesi verilerini txt dosyasına kaydeden kod
    public static void savePlaylists(List<String> playlistLines) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(PLAYLIST_FILE))) {
            for (String line : playlistLines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Çalma listesi kaydederken bir sorun oldu: " + e.getMessage());
        }
    }

    // Çalma listesi txt dosyasını okuyup liste olarak döndüren kod
    public static List<String> loadPlaylists() {
        List<String> lines = new ArrayList<>();
        File file = new File(PLAYLIST_FILE);
        if (!file.exists()) {
            return lines;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            System.out.println("Çalma listesi okuma hatası: " + e.getMessage());
        }
        return lines;
    }

    // Şarkı kataloğu şarkılarını txt dosyasına kaydeden kod
    public static void saveCatalog(List<Song> songs) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CATALOG_FILE))) {
            for (Song s : songs) {
                writer.write(s.getId() + ";" + s.getTitle() + ";" + s.getArtist() + ";" + s.getDurationInSeconds());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Katalog kaydederken bir sorun oldu: " + e.getMessage());
        }
    }

    // Şarkı kataloğu txt dosyasını okuyup Song listesi döndüren kod
    public static List<Song> loadCatalog() {
        List<Song> songs = new ArrayList<>();
        File file = new File(CATALOG_FILE);
        if (!file.exists()) {
            return songs;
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
                    songs.add(new Song(id, title, artist, duration));
                }
            }
        } catch (Exception e) {
            System.out.println("Katalog okuma hatası: " + e.getMessage());
        }
        return songs;
    }
}