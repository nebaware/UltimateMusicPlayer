import javazoom.jl.player.advanced.AdvancedPlayer;
import javazoom.jl.player.JavaSoundAudioDevice;

import javax.sound.sampled.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class UltimateMusicPlayer extends JFrame {

    // Audio State
    private AdvancedPlayer player;
    private Thread playThread;
    private File currentFile;
    private long totalBytes = 0;
    private long bytesRead = 0;
    private long lastPausedByte = 0;

    private boolean isPlaying = false;
    private boolean isPaused = false;
    private boolean isShuffle = false;
    private boolean isRepeat = false;

    // UI Components
    private DefaultListModel<File> listModel = new DefaultListModel<>();
    private JList<File> songList = new JList<>(listModel);
    private JLabel lblTitle, lblStatus, lblArtwork;
    private JProgressBar progressBar;
    private JButton btnPlay, btnShuffle, btnRepeat;
    private JSlider volSlider;
    private javax.swing.Timer uiTimer;
//
    public UltimateMusicPlayer() {
        setTitle("Real-Time MP3 Player Pro");
        setSize(900, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));

        initUI();
        initProgressTimer();
    }

    private void initUI() {
        // 1. PLAYLIST (WEST)
        songList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        songList.setCellRenderer(new SongRenderer());
        songList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) startNewSong();
            }
        });
        JScrollPane scroll = new JScrollPane(songList);
        scroll.setPreferredSize(new Dimension(280, 0));
        scroll.setBorder(BorderFactory.createTitledBorder("Playlist"));
        add(scroll, BorderLayout.WEST);

        // 2. CENTER PANEL (Artwork & Info)
        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setBorder(new EmptyBorder(10, 10, 10, 10));

        lblArtwork = new JLabel("No Artwork", SwingConstants.CENTER);
        lblArtwork.setPreferredSize(new Dimension(250, 250));
        lblArtwork.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        center.add(lblArtwork, BorderLayout.CENTER);

        JPanel info = new JPanel(new GridLayout(3, 1));
        lblTitle = new JLabel("Ready", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.addMouseListener(new MouseAdapter() {
            public void mouseReleased(MouseEvent e) {
                if (currentFile != null) {
                    double pct = (double) e.getX() / progressBar.getWidth();
                    seekTo((long) (pct * totalBytes));
                }
            }
        });

        lblStatus = new JLabel("Stopped", SwingConstants.CENTER);
        info.add(lblTitle);
        info.add(progressBar);
        info.add(lblStatus);
        center.add(info, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        // 3. CONTROLS (SOUTH)
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        btnShuffle = new JButton("🔀 Shuffle OFF");
        btnRepeat = new JButton("🔁 Repeat OFF");
        JButton btnPrev = new JButton("⏮");
        btnPlay = new JButton("▶ Play");
        JButton btnStop = new JButton("⏹ Stop");
        JButton btnNext = new JButton("⏭");

        volSlider = new JSlider(0, 100, 75);
        volSlider.setPreferredSize(new Dimension(120, 20));

        controls.add(btnShuffle);
        controls.add(btnPrev);
        controls.add(btnPlay);
        controls.add(btnStop);
        controls.add(btnNext);
        controls.add(btnRepeat);
        controls.add(new JLabel(" 🔊"));
        controls.add(volSlider);
        add(controls, BorderLayout.SOUTH);

        // ACTIONS
        btnPlay.addActionListener(e -> handlePlayPause());
        btnStop.addActionListener(e -> stopSong());
        btnNext.addActionListener(e -> playNext());
        btnPrev.addActionListener(e -> playPrev());
        btnShuffle.addActionListener(e -> toggleShuffle());
        btnRepeat.addActionListener(e -> toggleRepeat());
        volSlider.addChangeListener(e -> updateVolume());

        // MENU
        JMenuBar mb = new JMenuBar();
        JMenu m = new JMenu("File");
        JMenuItem open = new JMenuItem("Add MP3 Files");
        open.addActionListener(e -> chooseFiles());
        m.add(open);
        mb.add(m);
        setJMenuBar(mb);
    }

    /* ================= AUDIO LOGIC ================= */

    private void handlePlayPause() {
        if (currentFile == null) {
            if (!listModel.isEmpty()) {
                songList.setSelectedIndex(0);
                startNewSong();
            }
            return;
        }

        if (isPlaying) pauseSong();
        else resumeSong();
    }

    private void startNewSong() {
        File selected = songList.getSelectedValue();
        if (selected == null) return;
        
        stopAudio();
        currentFile = selected;
        totalBytes = selected.length();
        lastPausedByte = 0;
        bytesRead = 0;
        
        lblTitle.setText(selected.getName());
        updateArtwork(selected);
        play(0);
    }

    private void play(long skipBytes) {
        stopAudio();
        isPlaying = true;
        isPaused = false;
        btnPlay.setText("⏸ Pause");
        lblStatus.setText("Playing");

        playThread = new Thread(() -> {
            try {
                FileInputStream fis = new FileInputStream(currentFile);
                fis.skip(skipBytes);
                
                // Wrap stream to track progress
                InputStream trackedStream = new InputStream() {
                    public int read() throws IOException {
                        int b = fis.read();
                        if (b != -1) bytesRead++;
                        return b;
                    }
                    public int read(byte[] b, int off, int len) throws IOException {
                        int n = fis.read(b, off, len);
                        if (n != -1) bytesRead += n;
                        return n;
                    }
                    public void close() throws IOException { fis.close(); }
                };

                bytesRead = skipBytes;
                player = new AdvancedPlayer(trackedStream, createAudioDevice());
                player.play();

                // If song finishes naturally
                if (isPlaying && bytesRead >= totalBytes - 1024) {
                    SwingUtilities.invokeLater(() -> {
                        if (isRepeat) play(0);
                        else playNext();
                    });
                }
            } catch (Exception e) { 
                e.printStackTrace();
                stopSong();
            }
        });
        playThread.start();
    }

    private void pauseSong() {
        if (isPlaying) {
            isPlaying = false;
            isPaused = true;
            lastPausedByte = bytesRead;
            if (player != null) player.close();
            btnPlay.setText("▶ Resume");
            lblStatus.setText("Paused");
        }
    }

    private void resumeSong() {
        if (isPaused) play(lastPausedByte);
        else if (currentFile != null) startNewSong();
    }

    private void stopSong() {
        stopAudio();
        lastPausedByte = 0;
        bytesRead = 0;
        lblStatus.setText("Stopped");
        lblTitle.setText("Ready");
        btnPlay.setText("▶ Play");
        progressBar.setValue(0);
    }

    private void seekTo(long bytePos) {
        lastPausedByte = bytePos;
        if (isPlaying) play(bytePos);
        else {
            bytesRead = bytePos;
            progressBar.setValue((int) ((double) bytePos / totalBytes * 100));
        }
    }

    private void stopAudio() {
        isPlaying = false;
        if (player != null) player.close();
        if (playThread != null) playThread.interrupt();
    }

    /* ================= UTILS ================= */

    private void updateVolume() {
        // Handled via createAudioDevice during play, 
        // but real-time update requires searching active lines:
        try {
            Mixer.Info[] mixers = AudioSystem.getMixerInfo();
            for (Mixer.Info info : mixers) {
                Mixer mixer = AudioSystem.getMixer(info);
                for (Line line : mixer.getSourceLines()) {
                    if (line.isOpen() && line.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                        FloatControl gain = (FloatControl) line.getControl(FloatControl.Type.MASTER_GAIN);
                        float vol = volSlider.getValue() / 100f;
                        gain.setValue(gain.getMinimum() + (gain.getMaximum() - gain.getMinimum()) * vol);
                    }
                }
            }
        } catch (Exception ignored) {}
    }

    private JavaSoundAudioDevice createAudioDevice() {
        return new JavaSoundAudioDevice(); // Standard device
    }

    private void chooseFiles() {
        JFileChooser fc = new JFileChooser();
        fc.setMultiSelectionEnabled(true);
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            for (File f : fc.getSelectedFiles()) listModel.addElement(f);
        }
    }

    private void initProgressTimer() {
        uiTimer = new javax.swing.Timer(200, e -> {
            if (isPlaying && totalBytes > 0) {
                int progress = (int) (((double) bytesRead / totalBytes) * 100);
                progressBar.setValue(progress);
            }
        });
        uiTimer.start();
    }

    private void playNext() {
        if (listModel.isEmpty()) return;
        int idx = songList.getSelectedIndex();
        if (isShuffle) idx = new Random().nextInt(listModel.size());
        else idx = (idx + 1) % listModel.size();
        songList.setSelectedIndex(idx);
        startNewSong();
    }

    private void playPrev() {
        if (listModel.isEmpty()) return;
        int idx = (songList.getSelectedIndex() - 1 + listModel.size()) % listModel.size();
        songList.setSelectedIndex(idx);
        startNewSong();
    }

    private void toggleShuffle() {
        isShuffle = !isShuffle;
        btnShuffle.setText("🔀 Shuffle " + (isShuffle ? "ON" : "OFF"));
        btnShuffle.setForeground(isShuffle ? Color.BLUE : Color.BLACK);
    }

    private void toggleRepeat() {
        isRepeat = !isRepeat;
        btnRepeat.setText("🔁 Repeat " + (isRepeat ? "ON" : "OFF"));
        btnRepeat.setForeground(isRepeat ? Color.BLUE : Color.BLACK);
    }

    private void updateArtwork(File f) {
        File dir = f.getParentFile();
        File[] imgs = dir.listFiles((d, name) -> name.endsWith(".jpg") || name.endsWith(".png"));
        if (imgs != null && imgs.length > 0) {
            ImageIcon icon = new ImageIcon(new ImageIcon(imgs[0].getAbsolutePath())
                .getImage().getScaledInstance(250, 250, Image.SCALE_SMOOTH));
            lblArtwork.setIcon(icon);
            lblArtwork.setText("");
        } else {
            lblArtwork.setIcon(null);
            lblArtwork.setText("No Artwork");
        }
    }

    static class SongRenderer extends DefaultListCellRenderer {
        public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
            JLabel label = (JLabel) super.getListCellRendererComponent(l, v, i, s, f);
            if (v instanceof File) label.setText(" 🎵 " + ((File) v).getName());
            label.setBorder(new EmptyBorder(5, 5, 5, 5));
            return label;
        }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new UltimateMusicPlayer().setVisible(true));
    }
}