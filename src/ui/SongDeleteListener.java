package ui;

public interface SongDeleteListener {//katalofdan şarkı silinince diğer modüllere haver veren köprü
    void onSongDeleted(int songId);//silinen şarkının id'sini diğerlerine bildirir.
}
