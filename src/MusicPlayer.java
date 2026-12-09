import model.Song;
import playlist.DoublyLinkedPlaylist;

/*şarkı çalma mantığını yönetir. İstek kuyruğunda şarkı varsa önce o çalar. 
İstekler bitince çalma listesinde kaldığı yerden devam eder */

public class MusicPlayer{
    private LinkedQueue requestQueue;
    //istek kuyruğu
    private DoublyLinkedPlaylist playlist;
    //normal çalma listesi
    private boolean playlistStarted;
    //çalma listesi başlatıldı mı?
    private Song currentSong;
    //şuan çalan şarkı

public MusicPlayer(DoublyLinkedPlaylist playlist){
    this.requestQueue = new LinkedQueue();
    this.playlist = playlist;
    this.playlistStarted = false;
}
//kullanıcı baska bir çalma listesini seçtiğinde oynatıcının listesini gunceller
public void setPlaylist(DoublyLinkedPlaylist newPlaylist){
    if(newPlaylist != null && this.playlist != newPlaylist){
        this.playlist =newPlaylist;
        this.playlistStarted = false; // yeni liste başlasın
    }
}
//çalma listesinin ortasındaki belirli bir şarkıdan başlatır
public Song playFromPlaylist(DoublyLinkedPlaylist target , Song song){
    if(target == null || song == null)return  null;
    this.playlist = target;
    Song started = target.playSong(song);
    if(started != null){
        //sonraki deyince 1 e dönmesin buradan devam etsin
        this.playlistStarted = true; 
        this.currentSong = started;
    }
    return started;
}

//katalogdan direkt çalma veya önceki sonrası senkronu için
public void setCurrentSong(Song song){
    this.currentSong = song;
}
// aktif çalma listesi silinirse referansı fgübeli bir şekilde sıfırlar
public void handlePlaylistDeleted(DoublyLinkedPlaylist deleted,DoublyLinkedPlaylist fallback){
    if(this.playlist == deleted){
        this.playlist = fallback;
        this.playlistStarted = false;
    }
}
public void cancelAllRequests(int songId){
    requestQueue.cancelAll(songId);
}
public void updateSong(Song updated){
    requestQueue.updateSong(updated);
    if(currentSong != null && updated != null && currentSong.getId() == updated.getId()){
        currentSong.setTitle(updated.getTitle());
        currentSong.setArtist(updated.getArtist());
        currentSong.setDurationInSeconds(updated.getDurationInSeconds());

    }
}

// kullanıcı istek gönderdiğinde kuyruğun sonuna eklenir.
public void addRequest(Song song){
    requestQueue.enqueue(song);
}

//istek iptali kuyruktaki şarkıyı id'sine göre çıkarır.
public Song cancelRequest(int songId){
    return requestQueue.cancel(songId);
}
//Tablo için kuyruktaki istekleri sırayla dizi olarak verir
public Song[] getRequests(){
    return requestQueue.toArray();
}
//şuan çalan şarkı eğer  şarkı çalmıyorsa null 
public Song getCurrentSong(){
    return currentSong;
}
//sıradaki isteği şimdi çal butonu : kuyruğun başındaki isteği çalar
//kuyruk boşsa uyarı verip null döndürür
public Song playRequestNow(){
    if(requestQueue.isEmpty()){
        System.out.println("UYARI : Istek kuyruğu bos,calinacak istek yok!");
        return null;
    }
    currentSong =  requestQueue.dequeue();
    System.out.println("[ISTEK] Caliyor : " + currentSong);
    return currentSong;
}

//Kuyruktaki istek varken çalma listesi yerine istek şarkısı çalar
//İstekler bitince normal çakma listesine döner.

public Song playNext() {

if(!requestQueue.isEmpty()){
    currentSong = requestQueue.dequeue();
    System.out.println("[ISTEK] Caliyor: " + currentSong );

    return currentSong;
}
if(playlist == null){
    currentSong = null;
    return null;
}

Song song;

if(!playlistStarted){
    song = playlist.playFirst();
    //baştan başla
    playlistStarted = true;
}
else{
  song = playlist.nextSong();
  //kaldığı yerden devam
}

if(song != null){
    currentSong = song;
    System.out.println("[LISTE] Caliyor :" + song);

    return song;
}
playlistStarted = false;
currentSong = null;
System.out.println("UYARI : Calinacak sarki kalmadi!");
return null;

}
}
