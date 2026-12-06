import model.Song;
import playlist.DoublyLinkedPlaylist;




 //silme güvenliği ve istek bitiş senaryosu testi
public class RequestFlowTest {
    public static void main(String[] args){
        DoublyLinkedPlaylist liste = new DoublyLinkedPlaylist("Test Listesi");

        liste.addLast(new Song(1, "sarki 1", "sanatci 1", 100));
        liste.addLast(new Song(2, "sarki 2", "sanatci 2", 110));

        MusicPlayer player = new MusicPlayer(liste);

        Song a = new Song(10, "ıstek 1", "sanatci 1", 110);
        Song b = new Song(11, "ıstek 2", "sanatci 2", 120);
        Song c = new Song(12, "ıstek 3", "sanatci 3", 130);

        player.addRequest(a);
        player.addRequest(b);
        player.addRequest(c);

        //katalogdan silinen şarkı istek kuyruğundan da silinmeli

        System.out.println("--- Katalogdan Istek 2 Silindi ---");
        player.cancelRequest(b.getId());
        System.out.println("Kuyrukta kalan: " + player.getRequests().length);

        //kuyrukta olmanayan bir şarkı silinirse program kapanmamalı

        System.out.println("\n kuyrukta olmayan sarki silindi");
        //uyarı
        player.cancelRequest(99);

        //istekler bitince otomatik olarak çalma listelerien döenr
        System.out.println("İstek bitisi senaryosu");
        player.playNext(); // istek 1
        player.playNext(); // istek 3
        player.playNext(); // Liste 1 , listeye dönüş
        player.playNext(); // Liste 2

        System.out.println("Her sey bitti");
        player.playNext(); // uyaru
    }
}
