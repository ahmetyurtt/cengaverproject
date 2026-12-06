import model.Song;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import playlist.DoublyLinkedPlaylist;

import static org.junit.jupiter.api.Assertions.*;





//MusicPlayer sınıfının öncelik kontrolü, listeye dönüş ve silme güvenliği testleri
public class MusicPlayerJUnitTest {

    private DoublyLinkedPlaylist playlist;
    private MusicPlayer player;
    private Song l1,l2,l3;
    private Song r1,r2,r3;

    @BeforeEach
    void setUp(){
        playlist = new DoublyLinkedPlaylist("Test Listesi");
        l1 = new Song(1, "sarki 1", "sanatci 1", 200);       
        l2 = new Song(2, "sarki 2", "sanatci 2", 210);
        l3 = new Song(3, "sarki 3", "sanatci 3", 220);
        playlist.addLast(l1);
        playlist.addLast(l2);
        playlist.addLast(l3);

        player = new MusicPlayer(playlist);

        r1 = new Song(10, "ilk", "ilk sanatci", 120);
        r2 = new Song(11, "ikinci", "ikinci sanatci", 132);
        r3 = new Song(12, "ücüncü", "ücüncü sanatci", 142);
    }

        @Test
        void testPriorityRequestAndReturnToPlaylist(){
            assertEquals(l1,player.playNext());

            player.addRequest(r1);
            player.addRequest(r2);
            player.addRequest(r3);

            assertEquals(r2, player.cancelRequest(11));

            assertEquals(r1 , player.playNext());
            assertEquals(r3 , player.playNext());

             assertEquals(l2 , player.playNext());
             assertEquals(l3 , player.playNext());

             assertNull(player.playNext());
        }
        @Test
        void testPlayRequestNow(){
            assertNull(player.playRequestNow());

            player.addRequest(r1);
            assertEquals(r1, player.playRequestNow());
            assertEquals(r1 ,player.getCurrentSong());
            assertEquals(0, player.getRequests().length);
        }

        @Test 
        void testDeletedSongRemovedSafelyFromQueue(){
            player.addRequest(r1);
            player.addRequest(r2);
            player.addRequest(r3);

            assertEquals(r2 , player.cancelRequest(r2.getId()));
            assertEquals(2 , player.getRequests().length);

            assertNull(player.cancelRequest(999));
            assertEquals(2,player.getRequests().length);
        

    }
    
}
