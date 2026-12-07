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
    @Test
    public void testSortByTitleAndArtist() { // ada ve sanatciya gore A-Z siralama testi
        DynamicSongArray katalog = new DynamicSongArray();
        katalog.add(new Song(1, "Zeybek", "Tarkan", 210));
        katalog.add(new Song(2, "Adini Sen Koy", "Muslum Gurses", 250));
        katalog.add(new Song(3, "Gulpembe", "Baris Manco", 300));

        katalog.sortByTitle();
        assertEquals("Adini Sen Koy", katalog.get(0).getTitle());
        assertEquals("Gulpembe", katalog.get(1).getTitle());
        assertEquals("Zeybek", katalog.get(2).getTitle());

        katalog.sortByArtist();
        assertEquals("Baris Manco", katalog.get(0).getArtist());
        assertEquals("Muslum Gurses", katalog.get(1).getArtist());
        assertEquals("Tarkan", katalog.get(2).getArtist());
    }

    @Test
    public void testBinarySearchByTitle() { // ada gore ikili arama testi
        DynamicSongArray katalog = new DynamicSongArray();
        katalog.add(new Song(1, "Zeybek", "Tarkan", 210));
        katalog.add(new Song(2, "Gulpembe", "Baris Manco", 300));
        katalog.add(new Song(3, "Begonvil", "Sezen Aksu", 240));

        Song bulunan = katalog.binarySearchByTitle("gulpembe");
        assertNotNull(bulunan);
        assertEquals(2, bulunan.getId());
        assertNull(katalog.binarySearchByTitle("Yok Boyle Sarki"));
    }

    @Test
    public void testBinarySearchAfterDurationSort() { // sureye gore siralandiktan sonra ID aramasi bozulmamali
        DynamicSongArray katalog = new DynamicSongArray();
        katalog.add(new Song(1, "Uzun", "A", 400));
        katalog.add(new Song(2, "Kisa", "B", 120));
        katalog.add(new Song(3, "Orta", "C", 250));

        katalog.sortByDuration(); // ID sirasi bozuldu (2, 3, 1 oldu)
        Song bulunan = katalog.binarySearchById(1); // icinde sortById calisacagi icin bulmali
        assertNotNull(bulunan);
        assertEquals(1, bulunan.getId());
    }
}
