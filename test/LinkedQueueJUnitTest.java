import model.Song;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;





//LinkedQueue sınıfının FIFO ,ipral ,rear=null ve boş kuyruk testleri
public class LinkedQueueJUnitTest {
    
    private LinkedQueue queue;
    private Song s1,s2,s3;

    @BeforeEach
    void setUp() {
        queue = new LinkedQueue();
        s1  = new Song(1, "Beyaz", "Ebru Gündes", 250);
        s2 = new Song(2, "Cehennemde Bi Gölge", "Kayra", 154);
        s3 = new Song(3, "Gönlüm Hoş Değil", "Muhsin Akarsu", 198);

    }
    //3 istek atıp sırayla çıkararak FIFO mantığını doğrular

    @Test  
    void testEnqueueAndDequeueFIFO(){
        queue.enqueue(s1);
        queue.enqueue(s2);
        queue.enqueue(s3);

        assertEquals(3 , queue.size());
        assertEquals(s1 , queue.peek());
        assertEquals(s1 , queue.dequeue());
        assertEquals(s2 , queue.dequeue());
        assertEquals(s3 , queue.dequeue());
        assertTrue(queue.isEmpty());
    }

    //tek eleman  varken çıkarılınca rear'ın null olduğunu doğrular
    @Test
    void testSingleElementDequeuesSetsRearNull(){
        queue.enqueue(s1);
        assertFalse(queue.isRearNull());

        assertEquals(s1,queue.dequeue());
        assertTrue(queue.isEmpty());
        assertTrue(queue.isRearNull());
    }

    //kuyruk boşken dequeue ve safeDequeue çökmeden null dönmeli
    @Test
    void testDequeueWhenEmptyReturnsNullSafely(){
        assertTrue(queue.isEmpty());
        assertNull(queue.dequeue());
        assertNull(queue.safeDequeue());
        assertNull(queue.peek());

    }

    //aradan , baştan ve sondan istek iptali ve olmayan istek kontrolü
    @Test
    void testCancelMiddleFirstAndLast(){
        queue.enqueue(s1);
        queue.enqueue(s2);
        queue.enqueue(s3);

        //oratadaki
        Song cancelled = queue.cancel(2);
        assertEquals(s2 , cancelled);
        assertEquals(2 , queue.size());

        //kuyrukta kalanlar
        Song[] kalanlar = queue.toArray();
        assertEquals(2,kalanlar.length);
        assertEquals(s1,kalanlar[0]);
        assertEquals(s3,kalanlar[1]);

        //olmayan id iptal edilmeye calısırsa null dönmeli

        assertNull(queue.cancel(99));

        //sonrakini ve baştakini de iptal et

        assertEquals(s3, queue.cancel(3));
        assertEquals(s1 ,queue.cancel(1));

        assertTrue(queue.isEmpty());
        assertTrue(queue.isRearNull());
    }


    }

