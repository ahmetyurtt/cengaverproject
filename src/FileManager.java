import datastructures.DynamicSongArray;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import model.Song;
import playlist.DoublyLinkedPlaylist;


public class FileManager {
    private static final String File_Name="gecmis_sarki_listesi.txt";

    //yığın (stack) deki verileri dosyaya kaydeden kod

    public static void saveHistory(SongHistoryStack stack){
        try(BufferedWriter writer=new BufferedWriter(new FileWriter(File_Name))){
            StackNode current = stack.getTop();
            while(current!=null){
                Song s=current.song;
                //Bilgileri yazdıran kod->
                writer.write(s.getId()+" ; "+s.getTitle()+" ; "+s.getArtist()+" ; "+s.getDurationInSeconds());
                writer.newLine();//alt satira geçer
                current=current.next;

            }
        
        }catch(IOException e){
            System.out.println("Kaydederken bir sorun oldu :( " +e.getMessage());

        }
    }

    //program açılınca önceden kaydedilen geçmişi tekrardan uygulamaya yükleyen kod
    public static void loadHistory(SongHistoryStack stack){
        File file = new File(File_Name);
        if(!file.exists()) return; //dosya yoksa hata veren kod

         SongHistoryStack tempStack=new SongHistoryStack();
        try(BufferedReader reader=new BufferedReader(new FileReader(file))){
            String line;
            while((line=reader.readLine()) !=null){
                String[] parts=line.split(";");
                if (parts.length==4){
                    int id=Integer.parseInt(parts[0]);
                    String tittle=parts[1];
                    String artist=parts[2];
                    int duration=Integer.parseInt(parts[3]);
                    tempStack.push(new Song(id,tittle,artist,duration));
                }

            }
            while(!tempStack.isEmpty()){
                stack.push(tempStack.pop());
            }}
            catch(Exception e){
                System.out.println("okuma hatası"+e.getMessage());
            }
        


    }
    //katalogdaki şarkıları txt ye kaydeder
    public static void saveCatalog(DynamicSongArray catalog){
        if(catalog==null)return;

        try(BufferedWriter writer = new BufferedWriter(new FileWriter("şarkı_kataloğu.txt"))){
            for(int i=0;i<catalog.getSize();i++){
                Song s=catalog.get(i);
                if(s!=null){
                    writer.write(s.getId()+" ; "+s.getTitle()+" ; " + s.getArtist() +" ; "+s.getDurationInSeconds());
                    writer.newLine();
                }
            }
        }catch(IOException e){
            System.out.println("Katalog kaydetme hatası:"+ e.getMessage());

        }
    }

    public static void loadCatalog(DynamicSongArray catalog){
        File file = new File("şarkı_kataloğu.txt");
        if(!file.exists() || catalog==null)return;

        try(BufferedReader reader = new BufferedReader(new FileReader(file))){
            String line;
            while((line=reader.readLine()) !=null){
                String[] parts = line.split(";");
                if(parts.length==4){
                    int id=Integer.parseInt(parts[0]);
                    String title=parts[1];
                    String artist=parts[2];
                    int duration=Integer.parseInt(parts[3]);
                    catalog.add(new Song(id, title, artist, duration));

                }
            }
        } catch(Exception e){
            System.out.println("Şarkı kataloğu okunurken bir sorun oldu"+e.getMessage());

        }
    }

    //çalma listelerini txt ye kaydeden kısım
    public static void savePlaylists(DoublyLinkedPlaylist[] playlists){
        if(playlists==null)return;
        try(BufferedWriter writer = new BufferedWriter(new FileWriter("calma_listeleri_listesi.txt"))){
            for(int i=0;i<playlists.length;i++){
                DoublyLinkedPlaylist pl=playlists[i];
            if(pl!=null){
                Song[] songs = pl.getAllSongs();
              for(int j =0;j<songs.length;j++){
                Song s = songs[j];
                if(s!=null){
                    writer.write(pl.getName()+" ; "+s.getId()+" ; "+s.getTitle() + " ; "+s.getArtist()+" ; "+s.getDurationInSeconds() );
                    writer.newLine();
                }
              }
            }
        }
            }catch(IOException e){
                System.out.println("Çalma listesinde sorun oluştu"+ e.getMessage());

            }
        }

             public static void loadPlaylists(DoublyLinkedPlaylist[] playlists){
                File file = new File("calma_listeleri_listesi.txt");
                if(!file.exists()||playlists==null)return;
                try(BufferedReader reader=new BufferedReader(new FileReader(file))){
                    String line;
                    while((line=reader.readLine()) !=null){
                    String[] parts =line.split(" ; ");
                    if(parts.length==5){
                        String listName = parts[0];
                        Song s= new Song (
                            Integer.parseInt(parts[0]) , parts[2],parts[3],Integer.parseInt(parts[4]));
                    
                        for(int i=0;i<playlists.length;i++){
                            if(playlists[i] != null&& playlists[i].getName().equals(listName)){
                                playlists[i].addLast(s);
                                break;
                            }
                        }
                        
                    }
                    }
                }catch(Exception e){
                    System.out.print("Çalma listesi okurken hata oldu"+e.getMessage());
                }
             }
            }



