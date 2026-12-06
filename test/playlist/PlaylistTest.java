package playlist;

import model.Song;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PlaylistTest {

    private Song s1,s2,s3,s4;
    private DoublyLinkedPlaylist spor;
    private PlaylistManager manager;

    @BeforeEach
    void setUp() {
        s1 = new Song(1,"KTS","manifest",220);
        s2 = new Song(2,"Tralala","manifest",200);
        s3 = new Song(3,"Snap","manifest",250);
        s4 = new Song(4,"Ayrılıyoruz","Zeki Arkun",190);

        spor = new DoublyLinkedPlaylist("Spor");
        spor.addLast(s1);
        spor.addLast(s2);
        spor.addLast(s3);

        manager = new PlaylistManager();
        manager.addPlaylist(spor);
    }

    @Test
    void testAddLastAndNavigation(){
        assertEquals(3,spor.getSize());
        assertEquals("KTS",spor.playFirst().getTitle());
        assertEquals("Tralala",spor.nextSong().getTitle());
        assertEquals("Snap",spor.nextSong().getTitle());
        assertNull(spor.nextSong());
        assertEquals("Tralala",spor.prevSong().getTitle());
    }

    @Test
    void testMoveUpMiddleAndTail(){
        spor.moveUp(s3);
        Song[] songs = spor.getAllSongs();
        assertEquals("KTS",songs[0].getTitle());
        assertEquals("Snap",songs[1].getTitle());
        assertEquals("Tralala",songs[2].getTitle());

        //head bpzulmasın
        spor.moveUp(s1);
        assertEquals("KTS",spor.getAllSongs()[0].getTitle());
    }

    @Test
    void testMoveDownAndTail(){
        spor.moveDown(s1);
        Song[] songs = spor.getAllSongs();
        assertEquals("Tralala",songs[0].getTitle());
        assertEquals("KTS",songs[1].getTitle());
        assertEquals("Snap",songs[2].getTitle());

        //tail bozulmasın
        spor.moveDown(s3);
        assertEquals("Snap",spor.getAllSongs()[2].getTitle());
    }

    @Test
    void testRemoveSongAndClear(){
        spor.removeSong(s2);
        assertEquals(2,spor.getSize());
        assertFalse(spor.containsSong(s2));

        spor.clear();
        assertEquals(0,spor.getSize());
        assertNull(spor.playFirst());
    }

    @Test
    void testPlaylistManagerSearchAndCrossQuery(){
        DoublyLinkedPlaylist yol = new DoublyLinkedPlaylist("Yol");
        yol.addLast(s2);
        yol.addLast(s4);
        manager.addPlaylist(yol);

        assertNotNull(manager.findPlaylistByName("spor"));
        assertEquals("Yol",manager.findPlaylistByName("YOL").getName());
        assertNull(manager.findPlaylistByName("OlmayanListe"));

        assertEquals(2, manager.findPlaylistsContainingSong(s2).length);
        assertEquals(1,manager.findPlaylistsContainingSong(s4).length);

    }

    @Test
    void testPlaylistManagerRemoveAndResize() {
        for (int i = 1; i <= 6; i++){
            manager.addPlaylist(new DoublyLinkedPlaylist("Liste "+i));
        }
        assertEquals(7,manager.getSize());

        assertTrue(manager.removePlaylist("Spor"));
        assertEquals(6,manager.getSize());
        assertNull(manager.findPlaylistByName("Spor"));

    }

    @Test
    void testCascadeDeleteFromAllPlaylists(){
        DoublyLinkedPlaylist yol = new DoublyLinkedPlaylist("Yol");
        yol.addLast(s2);
        yol.addLast(s4);
        manager.addPlaylist(yol);

        manager.removeSongFromAllPlaylists(2);

        assertFalse(spor.containsSong(s2));
        assertFalse(yol.containsSong(s2));
        assertEquals(2,spor.getSize());
        assertEquals(1,yol.getSize());
    }

    @Test
    void testActiveSongDeletedAndEmptyStatus(){
        spor.playFirst();
        spor.removeSongById(1);
        assertEquals("Tralala",spor.getCurrentSong().getTitle());

        spor.nextSong();
        spor.removeSongById(3);
        assertEquals("Tralala",spor.getCurrentSong().getTitle());

        spor.removeSongById(2);
        assertNull(spor.getCurrentSong());
        assertEquals("Çalma listesi boş!",spor.getCurrentSongStatus());
    }

}