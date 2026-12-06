import model.Song;
import playlist.DoublyLinkedPlaylist;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;


import java.awt.*;
 

//panelin tek başıan denemesi için demo pencere , katalog  istek kuyruğu
public class RequestQueueDemo {
    public static void main(String[] args){

        DoublyLinkedPlaylist liste = new DoublyLinkedPlaylist("Demo Liste");
        liste.addLast(new Song(1, "sarki 1", "sanatci 1", 120));
        liste.addLast(new Song(2, "sarki 2", "sanatci 2", 110));
        liste.addLast(new Song(3, "sarki 3", "sanatci 3", 150));

        MusicPlayer player = new MusicPlayer(liste);
        RequestQueuePanel queuePanel = new RequestQueuePanel(player);

        //rasgele katalog
        Song[] catalog = {
            new Song(10,"Beyaz","Ebru Gundes",250),
            new Song(11, "Gecmisi Gelecegiem Sikayet Et", "No1", 234),
            new Song(12, "Ending Credits", "Opeth", 218),

        };
        DefaultTableModel catalogModel = new DefaultTableModel(
            new String[]{"Şarkı","Sanatçı","Süre (sn)"}, 0);
        for (Song s : catalog){
            catalogModel.addRow(new Object[]{s.getTitle(),s.getArtist(),s.getDurationInSeconds()});

        }
        JTable catalogTable = new JTable(catalogModel);

        //katalogda sağ tıkla istek olarak ekle kısmı

        queuePanel.attachRequestMenu(catalogTable, row -> catalog[row]);

        JPanel left = new JPanel(new BorderLayout());
        left.add(new JLabel("Şarkı kataloğu (sağ tıkla)",SwingConstants.CENTER),BorderLayout.NORTH);

        left.add(new JScrollPane(catalogTable),BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,left, queuePanel);
        split.setDividerLocation(400);

        JFrame frame = new JFrame("İstek Kuyruğu demo");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000,450);
        frame.setLocationRelativeTo(null);
        frame.add(split);
        frame.setVisible(true);
    }
}
