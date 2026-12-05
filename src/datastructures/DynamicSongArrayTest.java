package datastructures;
import model.Song;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
public class DynamicSongArrayTest {

    @Test
    public void testAddAndResize(){//12 şarkı ekleyince kapasitenin 10dan 20 ye çıktığını test eder

        DynamicSongArray katalog=new DynamicSongArray();
        assertEquals(10,katalog.getCapacity());

        for(int i=1;i<=12;i++){
    katalog.add(new Song(i,"Şarkı "+i,"Sanatçı",200));
        }
        assertEquals(12,katalog.getSize());
        assertEquals(20,katalog.getCapacity());
    }
    @Test

    public void testRemoveById(){//aradan silme,sola kaydırma ve boş diziden silme testi
        DynamicSongArray katalog=new DynamicSongArray();
        assertFalse(katalog.removeById(1));

        katalog.add(new Song(1,"A","Sanatçı",100));
        katalog.add(new Song(2,"B","Sanatçı",200));
        katalog.add(new Song (3,"C","Sanatçı",200));

        assertTrue(katalog.removeById(2));
        assertEquals(2,katalog.getSize());
        assertEquals(3,katalog.get(1).getId());
        assertFalse(katalog.removeById(99));
    }
    @Test
    public void testUpdateSong(){//şarkı bilgilerini güncelleme testi
        DynamicSongArray katalog=new DynamicSongArray();
        katalog.add(new Song(1,"Eski Ad","Eski Sanatçı",150));
        assertTrue(katalog.updateSong(1,"Gülpembe","Barış Manço",300));
        assertEquals("Gülpembe",katalog.get(0).getTitle());
        assertEquals("Barış Manço",katalog.get(0).getArtist());
        assertEquals(300,katalog.get(0).getDurationInSeconds());
        assertFalse(katalog.updateSong(99,"X","Y",100));

    }

    @Test
    public void testSearchByTitle(){
        DynamicSongArray katalog=new DynamicSongArray();
        katalog.add(new Song(1,"Gülpembe","Barış Manço",300));
        Song bulunan=katalog.searchByTitle("gülpembe");
        assertNotNull(bulunan);
        assertEquals(1,bulunan.getId());
        assertNull(katalog.searchByTitle("Olmayan Şarkı"));

    }
    @Test public void testBinarySearchId(){//sıralı dizide binary search testi
        DynamicSongArray katalog=new DynamicSongArray();
        for(int i=1;i<=10;i++){
            katalog.add(new Song(i,"Şarkı"+ i,"Sanatçı",200));
        }
        Song bulunan=katalog.binarySearchById(7);
        assertNotNull(bulunan);
        assertEquals(7,bulunan.getId());
        assertNull(katalog.binarySearchById(99));
    }
    @Test
    public void testSortByDuration(){
        DynamicSongArray katalog=new DynamicSongArray();
        katalog.add(new Song(1,"Uzun","A",300));
        katalog.add(new Song(2,"Kısa","B",150));
        katalog.add(new Song(3,"Orta","C",220));

        katalog.sortByDuration();

        assertEquals(150,katalog.get(0).getDurationInSeconds());
        assertEquals(220,katalog.get(1).getDurationInSeconds());
        assertEquals(300,katalog.get(2).getDurationInSeconds());
    }
}
