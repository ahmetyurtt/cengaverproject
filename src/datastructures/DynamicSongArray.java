package datastructures;

import model.Song;

public class DynamicSongArray {
    //capacityyi şöyle düşünelim: Otobüsteki toplam koltuk sayısı. Size ise otobüste o an oturan yolcu sayısına denir.
  private Song[] songs; //Şarkıları arka planda tutan gerçek sabit dizimiz.
  private int size;
  private int capacity;
  public DynamicSongArray(){
      this.capacity=10; // Başta 10 kişilik bir yer ayıralım
      this.songs=new Song[capacity]; //Ramde 10 kutuluk dizi açtık (10 koltuk ekledik)
      this.size=0; //henüz hiç şarkı eklemedik (otobüste oturan kimse yok)
  }
  private void resize(){ //kapasite güncelleme işlemi fonksiyonu
      int yeniKapasite=capacity*2;
      Song[] yeniDizi=new Song[yeniKapasite];
      for(int i=0;i<size;i++){//Yeni açılan diziye önceki dizideki şarkıları tekrar ekleme işlemi.
          yeniDizi[i]=songs[i];
      }
              this.songs=yeniDizi;
              this.capacity=yeniKapasite;
  }
  public void add(Song song){// burda şarkı ekleme işlemini yapıyoruz ve bunun yanında resize yaparak kapasite dolarsa bunu arttırma işlemini de yapıyoruz.

      if(size==capacity){
          resize();
      }
      songs[size]=song;
      size++;
  }

    public int getSize() { // Şarkı sayısı kaça çıktı? kontrolü için bi getter ekleyelim
        return size;
    }

    public int getCapacity() { // kapasite kontrolü için de bir getter
        return capacity;
    }

    public void printAll() { //Dizideki tüm şarkıları alt alta görebilmek için bi fonksiyon.
        for (int i = 0; i < size; i++) {
            System.out.println(songs[i]);
        }
    }
        public boolean removeById ( int id){//İndekse göre veri silme işlemi için metod ekliyoruz.Veriyi sildikten sonra elemanları birer sola kaydırarak düzene koymamızda gerekiyor burda.
            for (int i = 0; i < size; i++) { //bu döngü arıyor bizim girdiğimiz değeri onu bulana kafar döner

                if (songs[i].getId() == id) {//bulduysan eğer.. demek
                    for (int j = i; j < size - 1; j++) {  //buradaki döngümüz ise boşluğu doldurmak. Yani bulup çıkarttığımız değerden sonra bir sola kaydırdı değerleri.

                        songs[j] = songs[j + 1];

                    }
                    songs[size - 1] = null;
                    size--;
                    return true;
                }

            }
            return false;

        }
        public boolean updateSong(int id,String newTitle,String newArtist,int newDurationInSeconds){//Burada yaptığımız şey tam olarak şu şarkının aktif kimliğini(ismini sanatçı adını vs) değiştirerek ona yeni bir kimlik yapmak.
      for(int i=0;i<size;i++){
          if(songs[i].getId()==id) {
              songs[i].setTitle(newTitle);
              songs[i].setArtist(newArtist);
              songs[i].setDurationInSeconds(newDurationInSeconds);
              return true;
          }
      }
      return false;
        }


      public Song searchByTitle(String title){ // başlığa göre şarkı arama metodu ekliyoruz.Tek tek tüm elemanları gezicek ve aradığını bulunca durucak bir metod yapıyoruz yani bu O(N) oluyor.
      for(int i=0;i<size;i++){
          if(songs[i].getTitle().equalsIgnoreCase(title)){ //equalsIgnoreCase büyük harfde olsa küçük harfde olsa o kelimeye eşit mi değil mi kontrolü yapıyor.
return songs[i]; //eğer varsa şarkıyı ver.
          }
      }
return null; // yoksa null ver dedik.
      }
    //ID'ye göre ikili arama (Binary Search)-O(log N)
    //Ön şart:Dizi ıd ye göre sıralı olmalıdır,o yüzden önce sortById çağırıyoruz
    public Song binarySearchById(int targetId){
      sortById();
      int low=0;
      int high=size-1;
      while(low<=high){//arama alanı bitene kadar devam et
          int mid=(low+high)/2;//ortadaki elemanın indeksi
          if(songs[mid].getId()==targetId){
              return songs[mid]; //aranan şarkı bulundu
          }
          if(targetId<songs[mid].getId()){
              high=mid-1;//aranan Id küçükse sol yarıya git
          }
          else{
              low=mid+1;//büyükse sağa
          }
      }
      return null;//bulamadık
    }
//şarkı adına göre ikili arama(binary search)
    public Song binarySearchByTitle(String targetTitle){
      if(targetTitle==null)return null;
      sortByTitle();//ikili aram öncesi dizi ada göre alfabetik sıralı olmalı
        int low=0;
        int high=size-1;
        while(low<=high){
            int mid =(low+high)/2;
            //compareToIgnoreCase;eşitse 0,aranan daha önceyse negatif,sonraysa pozitif döner
            int cmp=targetTitle.compareToIgnoreCase(songs[mid].getTitle());
            if(cmp==0){
                return songs[mid];//tam eşleşti bulundu

            }
            if(cmp<0){
                high=mid-1;//alfaabetik olarak soldan ara

            }
            else{
                low=mid+1;//alfabetik olarak sağdan ara
            }
        }
        return null;//blunamadı
    }
    //iki şarkının dizideki yerini değiştiren yardımcı metot(quickSort için)
    private void swap(int i,int j){
      Song temp=songs[i];//i.şarkı kaybolmasın diye geçici değişkende tut
      songs[i]=songs[j];//j.şarkıyı i ye taşı
      songs[j]=temp;//geçici şarkıyı j'ye koy
    }
    //iki şarkıyı seçilen kriterlere göre karşılaştırma
    //mode:1=Sure,2=şarkı adı(a-z),3=sanatçı(a-z),4=ıd
    private boolean kucukVeyaEsitMi(Song a,Song b,int mode){
      if (mode ==1){
          return a.getDurationInSeconds()<=b.getDurationInSeconds();
      } else if (mode==2) {
          return a.getTitle().compareToIgnoreCase(b.getTitle())<=0;
      }
      else if(mode==3){
          return a.getArtist().compareToIgnoreCase(b.getArtist())<=0;
      }
      else {
          return a.getId()<=b.getId();
      }
    }
    //diziyi pivot elemana göre küçükler (sol) ve büyükler (sağ) diye bölen metod
    private int partition(int low,int high,int mode){
      Song pivot=songs[high];
      int i=low-1;
      for (int j=low;j<high;j++){
          if(kucukVeyaEsitMi(songs[j],pivot,mode)){
              i++;
              swap(i,j);
          }
      }
      swap(i+1,high);
      return i+1;
    }
    //quickSort (hızlı sıralama)ama özyinelemeli metot
    private void quickSort(int low,int high,int mode){
      if(low<high){
          int pivotIndex=partition(low,high,mode);
          quickSort(low,pivotIndex-1,mode);//pivotun solunu sırala
          quickSort(pivotIndex+1,high,mode);//sağını sırala
      }
    }
    //sureye göre kısaadan uzuna sıralar(mode==1)
    public void sortByDuration() {
        if (size > 1) quickSort(0, size - 1, 1);
    }

    // Sarki adina gore A-Z siralar (mode = 2)
    public void sortByTitle() {
        if (size > 1) quickSort(0, size - 1, 2);
    }

    // Sanatci adina gore A-Z siralar (mode = 3)
    public void sortByArtist() {
        if (size > 1) quickSort(0, size - 1, 3);
    }

    // ID'ye gore kucukten buyuge siralar (mode = 4)
    public void sortById() {
        if (size > 1) quickSort(0, size - 1, 4);
    }

     public Song get(int index){//tablo şarkılayı tek tek okuyabilsin diye index ile getiren metod
      if(index>=0&&index<size){//eğer index geçerli bir sayı ise..
          return songs[index];//o şarkıyı döndür
      }
      else{
          return null;//değilse boş döndür
      }
    }
    }