import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.Song;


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

        List<Song> tempList = new ArrayList<>();
        try(BufferedReader reader=new BufferedReader(new FileReader(file))){
            String line;
            while((line=reader.readLine()) !=null){
                String[] parts=line.split(";");
                if (parts.length==4){
                    int id=Integer.parseInt(parts[0]);
                    String tittle=parts[1];
                    String artist=parts[2];
                    int duration=Integer.parseInt(parts[3]);
                    tempList.add(new Song(id,tittle,artist,duration));
                }

            }
            for(int i=tempList.size()-1;i>=0;i--){
                stack.push(tempList.get(i));

            }
        }
            catch(Exception e){
                System.out.println("okuma hatası"+e.getMessage());
            }
        


    }



}


