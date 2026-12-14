import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class MusicApp extends JFrame {

    private static final String NUMER_ZDAJACEGO = "00000000000";
    private static final Color BG_SEA_GREEN = Color.decode("#2E8B57");
    private static final Color ACCENT_GREEN = Color.decode("#61D918");

    private final List<MusicAlbum> albums = new ArrayList<>();
    private int currentIndex = 0;

    private JLabel lblArtist;
    private JLabel lblTitle;
    private JLabel lblSongs;
    private JLabel lblYear;
    private JLabel lblDownloads;
    private JLabel lblVinyl;
    private JButton btnPrev;
    private JButton btnNext;
    private JButton btnDownload;

    public MusicApp() {
        setTitle("MojeDźwięki, Wykonał: " + NUMER_ZDAJACEGO);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 420);
        setLocationRelativeTo(null);

        loadAlbums();
        initComponents();
        refreshView();
    }

    private void loadAlbums() {
        File file = new File("Dane.txt");
        if (!file.exists()) {
            file = new File("Data.txt");
        }

        if (!file.exists()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Nie znaleziono pliku Dane.txt ani Data.txt w katalogu roboczym.",
                    "Błąd danych",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file, StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {
                String artist = line.trim();
                if (artist.isEmpty()) {
                    continue;
                }

                String title = reader.readLine();
                String songsLine = reader.readLine();
                String yearLine = reader.readLine();
                String downloadsLine = reader.readLine();

                if (title == null || songsLine == null || yearLine == null || downloadsLine == null) {
                    break;
                }

                int songs = Integer.parseInt(songsLine.trim());
                int year = Integer.parseInt(yearLine.trim());
                long downloads = Long.parseLong(downloadsLine.trim());

                albums.add(new MusicAlbum(artist, title.trim(), songs, year, downloads));

                reader.mark(1024);
                String nextLine = reader.readLine();
                if (nextLine != null && !nextLine.trim().isEmpty()) {
                    reader.reset();
                }
            }
        } catch (IOException | NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Błąd odczytu pliku: " + ex.getMessage(),
                    "Błąd",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private ImageIcon loadScaledIcon(String path, Integer targetHeight, Integer targetWidth) {
        File f = new File(path);
        if (!f.exists()) {
            return null;
        }
        ImageIcon rawIcon = new ImageIcon(f.getAbsolutePath());
        Image img = rawIcon.getImage();
        int origW = rawIcon.getIconWidth();
        int origH = rawIcon.getIconHeight();
        if (origW <= 0 || origH <= 0) {
            return rawIcon;
        }

        int finalW;
        int finalH;
        if (targetHeight != null && targetWidth == null) {
            finalH = targetHeight;
            finalW = Math.max(1, (origW * targetHeight) / origH);
        } else if (targetWidth != null && targetHeight == null) {
            finalW = targetWidth;
            finalH = Math.max(1, (origH * targetWidth) / origW);
        } else {
            finalW = targetWidth != null ? targetWidth : origW;
            finalH = targetHeight != null ? targetHeight : origH;
        }

        return new ImageIcon(img.getScaledInstance(finalW, finalH, Image.SCALE_SMOOTH));
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 10));
        mainPanel.setBackground(BG_SEA_GREEN);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        btnPrev = new JButton();
        btnPrev.setContentAreaFilled(false);
        btnPrev.setBorderPainted(false);
        btnPrev.setFocusPainted(false);
        btnPrev.setCursor(new Cursor(Cursor.HAND_CURSOR));
        ImageIcon leftIcon = loadScaledIcon("obraz2.png", 70, null);
        if (leftIcon != null) {
            btnPrev.setIcon(leftIcon);
        } else {
            btnPrev.setText("<<");
            btnPrev.setForeground(Color.WHITE);
            btnPrev.setFont(new Font("SansSerif", Font.BOLD, 24));
        }
        btnPrev.addActionListener(e -> showPreviousAlbum());

        btnNext = new JButton();
        btnNext.setContentAreaFilled(false);
        btnNext.setBorderPainted(false);
        btnNext.setFocusPainted(false);
        btnNext.setCursor(new Cursor(Cursor.HAND_CURSOR));
        ImageIcon rightIcon = loadScaledIcon("obraz3.png", 70, null);
        if (rightIcon != null) {
            btnNext.setIcon(rightIcon);
        } else {
            btnNext.setText(">>");
            btnNext.setForeground(Color.WHITE);
            btnNext.setFont(new Font("SansSerif", Font.BOLD, 24));
        }
        btnNext.addActionListener(e -> showNextAlbum());

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(BG_SEA_GREEN);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 15, 5, 15);
        gbc.anchor = GridBagConstraints.WEST;

        lblVinyl = new JLabel();
        ImageIcon vinylIcon = loadScaledIcon("obraz.png", 240, null);
        if (vinylIcon != null) {
            lblVinyl.setIcon(vinylIcon);
        } else {
            lblVinyl.setText("[Brak obraz.png]");
            lblVinyl.setForeground(Color.WHITE);
        }

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridheight = 4;
        centerPanel.add(lblVinyl, gbc);

        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
        detailsPanel.setBackground(BG_SEA_GREEN);

        lblArtist = new JLabel(" ");
        lblArtist.setForeground(Color.WHITE);
        lblArtist.setFont(new Font("SansSerif", Font.PLAIN, 50));

        lblTitle = new JLabel(" ");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("SansSerif", Font.ITALIC, 30));

        JPanel metaPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 5));
        metaPanel.setBackground(BG_SEA_GREEN);

        lblSongs = new JLabel(" ");
        lblSongs.setForeground(ACCENT_GREEN);
        lblSongs.setFont(new Font("SansSerif", Font.PLAIN, 20));
        lblSongs.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 25));

        lblYear = new JLabel(" ");
        lblYear.setForeground(ACCENT_GREEN);
        lblYear.setFont(new Font("SansSerif", Font.PLAIN, 20));

        metaPanel.add(lblSongs);
        metaPanel.add(lblYear);

        JPanel downloadPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 10));
        downloadPanel.setBackground(BG_SEA_GREEN);

        lblDownloads = new JLabel(" ");
        lblDownloads.setForeground(ACCENT_GREEN);
        lblDownloads.setFont(new Font("SansSerif", Font.PLAIN, 20));
        lblDownloads.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 25));

        btnDownload = new JButton("Pobierz");
        btnDownload.setBackground(ACCENT_GREEN);
        btnDownload.setForeground(Color.BLACK);
        btnDownload.setFont(new Font("SansSerif", Font.BOLD, 20));
        btnDownload.setFocusPainted(false);
        btnDownload.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDownload.addActionListener(e -> handleDownload());

        downloadPanel.add(lblDownloads);
        downloadPanel.add(btnDownload);

        detailsPanel.add(lblArtist);
        detailsPanel.add(lblTitle);
        detailsPanel.add(metaPanel);
        detailsPanel.add(downloadPanel);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.gridheight = 4;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        centerPanel.add(detailsPanel, gbc);

        mainPanel.add(btnPrev, BorderLayout.WEST);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(btnNext, BorderLayout.EAST);

        setContentPane(mainPanel);
    }

    private void refreshView() {
        if (albums.isEmpty()) {
            return;
        }
        MusicAlbum current = albums.get(currentIndex);
        lblArtist.setText(current.getArtist());
        lblTitle.setText(current.getTitle());
        lblSongs.setText(current.getSongsNumber() + " utworów");
        lblYear.setText(String.valueOf(current.getYear()));
        lblDownloads.setText(String.valueOf(current.getDownloadNumber()));
    }

    private void showPreviousAlbum() {
        if (albums.isEmpty()) {
            return;
        }
        currentIndex = (currentIndex - 1 + albums.size()) % albums.size();
        refreshView();
    }

    private void showNextAlbum() {
        if (albums.isEmpty()) {
            return;
        }
        currentIndex = (currentIndex + 1) % albums.size();
        refreshView();
    }

    private void handleDownload() {
        if (albums.isEmpty()) {
            return;
        }
        albums.get(currentIndex).incrementDownloads();
        refreshView();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MusicApp app = new MusicApp();
            app.setVisible(true);
        });
    }
}