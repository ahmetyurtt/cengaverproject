package ui;

import model.Song;

public interface SongUpdateListener { // katalogdan sarki duzenlenince diger sekmelere haber verir
    void onSongUpdated(Song updatedSong);
}