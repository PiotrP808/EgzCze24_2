class MusicAlbum {
    private String artist;
    private String title;
    private int songsNumber;
    private int year;
    private long downloadNumber;

    public MusicAlbum(String artist, String title, int songsNumber, int year, long downloadNumber) {
        this.artist = artist;
        this.title = title;
        this.songsNumber = songsNumber;
        this.year = year;
        this.downloadNumber = downloadNumber;
    }

    public String getArtist() {
        return artist;
    }

    public String getTitle() {
        return title;
    }

    public int getSongsNumber() {
        return songsNumber;
    }

    public int getYear() {
        return year;
    }

    public long getDownloadNumber() {
        return downloadNumber;
    }

    public void incrementDownloads() {
        this.downloadNumber++;
    }
}
