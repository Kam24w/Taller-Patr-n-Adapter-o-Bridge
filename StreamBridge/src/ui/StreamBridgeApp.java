package ui;

import java.awt.*;
import java.awt.event.*;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Random;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicProgressBarUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import model.DeviceRegistry;
import model.PlaylistManager;
import model.PlaylistManager.Track;
import patterns.adapter.LegacyPlayer;
import patterns.adapter.LegacyPlayerAdapter;
import patterns.bridge.*;

public class StreamBridgeApp extends JFrame {
    static final Color BG       = new Color(10, 10, 15);
    static final Color SURFACE  = new Color(19, 19, 26);
    static final Color SURFACE2 = new Color(28, 28, 39);
    static final Color BORDER   = new Color(42, 42, 58);
    static final Color ACCENT   = new Color(124, 92, 252);
    static final Color ACCENT2  = new Color(252, 92, 125);
    static final Color ACCENT3  = new Color(92, 248, 203);
    static final Color TEXT     = new Color(240, 240, 248);
    static final Color MUTED    = new Color(107, 107, 136);
    static Font FONT_TITLE;
    static Font FONT_BODY;
    static Font FONT_SMALL;
    static Font FONT_MONO;

    static {
        try {
            FONT_TITLE = new Font("SansSerif", Font.BOLD, 14);
            FONT_BODY  = new Font("SansSerif", Font.PLAIN, 12);
            FONT_SMALL = new Font("SansSerif", Font.PLAIN, 10);
            FONT_MONO  = new Font("Monospaced", Font.PLAIN, 11);
        } catch (Exception e) {
            FONT_TITLE = new Font(Font.SANS_SERIF, Font.BOLD, 14);
            FONT_BODY  = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
            FONT_SMALL = new Font(Font.SANS_SERIF, Font.PLAIN, 10);
            FONT_MONO  = new Font(Font.MONOSPACED, Font.PLAIN, 11);
        }
    }
    private final PlaylistManager playlist = new PlaylistManager();
    private final DeviceRegistry  devices  = new DeviceRegistry();
    private boolean isPlaying  = false;
    private int     elapsed    = 0;
    private Timer   playTimer;
    private Timer   vizTimer;
    private JLabel       lblNowTitle, lblNowArtist, lblNowType, lblNowDevice;
    private JLabel       lblElapsed, lblDuration, lblArtwork;
    private JProgressBar progressBar;
    private JSlider      volSlider;
    private JLabel       lblVol;
    private JButton      btnPlay, btnPrev, btnNext, btnShuffle, btnRepeat;
    private JPanel       vizPanel;
    private JList<String> playlistView;
    private DefaultListModel<String> listModel;
    private JTextArea    logArea;
    private JPanel       devicePanel;
    private JComboBox<String> typeCombo;
    private JTextField inTitle, inArtist, inGenre, inExtra;
    private JLabel     lblExtra;
    private JSpinner   spnDuration;
    private final int    VIZ_BARS  = 24;
    private final int[]  vizHeights = new int[VIZ_BARS];
    private final Random rng = new Random();
    public StreamBridgeApp() {
        super("StreamBridge  Patrones Adapter & Bridge");
        initDevices();
        buildUI();
        loadDefaults();
        setVisible(true);
    }
    private void initDevices() {
        devices.addDevice(new Headphones("Sony WH-1000XM5", 88));
        devices.addDevice(new BluetoothSpeaker("JBL Flip 6", 75));
        devices.addDevice(new HDMIOutput("Samsung Smart TV"));
    }
    private void buildUI() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 740);
        setMinimumSize(new Dimension(900, 680));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout(0, 0));
        add(buildHeader(), BorderLayout.NORTH);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                                          buildLeftPanel(), buildRightPanel());
        split.setDividerLocation(310);
        split.setDividerSize(4);
        split.setBackground(BG);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);
        playTimer = new Timer(1000, e -> tickPlayback());
        vizTimer  = new Timer(100,  e -> tickVisualizer());
    }
    private JPanel buildHeader() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 10));
        p.setBackground(SURFACE);
        p.setBorder(new MatteBorder(0, 0, 1, 0, BORDER));

        JLabel logo = new JLabel("Stream");
        logo.setFont(FONT_TITLE.deriveFont(Font.BOLD, 20f));
        logo.setForeground(TEXT);
        JLabel logoB = new JLabel("Bridge");
        logoB.setFont(FONT_TITLE.deriveFont(Font.BOLD, 20f));
        logoB.setForeground(ACCENT);
        JLabel logoArr = new JLabel(" ");
        logoArr.setFont(FONT_TITLE.deriveFont(Font.BOLD, 20f));
        logoArr.setForeground(ACCENT2);

        p.add(logo); p.add(logoB); p.add(logoArr);
        p.add(Box.createHorizontalStrut(20));
        p.add(pill("ADAPTER", ACCENT));
        p.add(pill("BRIDGE",  ACCENT3));
        p.add(Box.createHorizontalStrut(10));
        JLabel sub = new JLabel("Patrones de Software  4 Semestre");
        sub.setFont(FONT_SMALL);
        sub.setForeground(MUTED);
        p.add(sub);
        return p;
    }

    private JLabel pill(String text, Color col) {
        JLabel l = new JLabel(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(col.getRed(), col.getGreen(), col.getBlue(), 40));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.setColor(new Color(col.getRed(), col.getGreen(), col.getBlue(), 120));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setOpaque(false);
        l.setForeground(col);
        l.setFont(FONT_SMALL.deriveFont(Font.BOLD));
        l.setBorder(new EmptyBorder(3, 10, 3, 10));
        return l;
    }
    private JPanel buildLeftPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(12, 12, 12, 6));

        p.add(buildDevicePanel());
        p.add(Box.createVerticalStrut(12));
        p.add(buildAddPanel());
        p.add(Box.createVerticalGlue());
        return p;
    }
    private JPanel buildDevicePanel() {
        JPanel card = card("  DISPOSITIVO DE SALIDA");
        card.add(sectionBadge(" Patrn Bridge", ACCENT3), BorderLayout.NORTH);

        devicePanel = new JPanel();
        devicePanel.setLayout(new BoxLayout(devicePanel, BoxLayout.Y_AXIS));
        devicePanel.setOpaque(false);
        devicePanel.setBorder(new EmptyBorder(8, 0, 8, 0));

        List<OutputDevice> devList = devices.getDevices();
        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < devList.size(); i++) {
            final int idx = i;
            OutputDevice d = devList.get(i);
            JToggleButton btn = deviceBtn(d.getDeviceName(),
                    d.getBattery() + "%", i == 0);
            group.add(btn);
            btn.addActionListener(e -> changeDevice(idx));
            devicePanel.add(btn);
            devicePanel.add(Box.createVerticalStrut(5));
        }

        card.add(devicePanel, BorderLayout.CENTER);
        JPanel volRow = new JPanel(new BorderLayout(6, 0));
        volRow.setOpaque(false);
        volRow.setBorder(new EmptyBorder(4, 0, 0, 0));
        JLabel vlbl = new JLabel("Vol");
        vlbl.setFont(FONT_SMALL); vlbl.setForeground(MUTED);
        volSlider = new JSlider(0, 100, 70);
        styleSlider(volSlider);
        lblVol = new JLabel("70%");
        lblVol.setFont(FONT_SMALL); lblVol.setForeground(TEXT);
        lblVol.setPreferredSize(new Dimension(32, 16));
        volSlider.addChangeListener(e -> lblVol.setText(volSlider.getValue() + "%"));
        volRow.add(vlbl, BorderLayout.WEST);
        volRow.add(volSlider, BorderLayout.CENTER);
        volRow.add(lblVol, BorderLayout.EAST);
        card.add(volRow, BorderLayout.SOUTH);
        return card;
    }

    private JToggleButton deviceBtn(String name, String sub, boolean selected) {
        JToggleButton b = new JToggleButton() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = isSelected()
                    ? new Color(ACCENT3.getRed(), ACCENT3.getGreen(), ACCENT3.getBlue(), 25)
                    : SURFACE2;
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                Color bc = isSelected() ? ACCENT3 : BORDER;
                g2.setColor(bc);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setLayout(new BorderLayout(8, 0));
        b.setOpaque(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setSelected(selected);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        b.setPreferredSize(new Dimension(270, 46));
        b.setBorder(new EmptyBorder(6, 10, 6, 10));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel lName = new JLabel(name); lName.setForeground(TEXT);  lName.setFont(FONT_BODY.deriveFont(Font.BOLD));
        JLabel lSub  = new JLabel(sub);  lSub.setForeground(MUTED);  lSub.setFont(FONT_SMALL);
        JPanel info = new JPanel(new GridLayout(2, 1, 0, 1)); info.setOpaque(false);
        info.add(lName); info.add(lSub);
        b.add(info, BorderLayout.CENTER);
        return b;
    }
    private JPanel buildAddPanel() {
        JPanel card = card("  AGREGAR CONTENIDO");
        card.add(sectionBadge(" Patrn Adapter", ACCENT), BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(8, 0, 0, 0));
        typeCombo = styledCombo(new String[]{"  Cancin", "  Podcast", "  Legacy (Adapter)"});
        typeCombo.addActionListener(e -> updateFormFields());
        form.add(labeledField("Tipo:", typeCombo));
        form.add(Box.createVerticalStrut(6));

        inTitle  = styledField("Ttulo...");
        inArtist = styledField("Artista / Presentador...");
        inGenre  = styledField("Gnero (ej: Rock)");
        lblExtra = new JLabel("BPM:"); lblExtra.setForeground(MUTED); lblExtra.setFont(FONT_SMALL);
        inExtra  = styledField("120");
        spnDuration = styledSpinner(180, 1, 7200);

        form.add(labeledField("Ttulo:", inTitle));
        form.add(Box.createVerticalStrut(5));
        form.add(labeledField("Artista:", inArtist));
        form.add(Box.createVerticalStrut(5));
        form.add(labeledField("Gnero:", inGenre));
        form.add(Box.createVerticalStrut(5));
        form.add(labeledField(lblExtra, inExtra));
        form.add(Box.createVerticalStrut(5));
        form.add(labeledField("Duracin (seg):", spnDuration));
        form.add(Box.createVerticalStrut(10));

        GradientButton btnAdd = new GradientButton("  Agregar a la Lista  ");
        btnAdd.addActionListener(e -> addTrack());
        btnAdd.setAlignmentX(Component.CENTER_ALIGNMENT);
        form.add(btnAdd);

        card.add(form, BorderLayout.CENTER);
        return card;
    }
    private JPanel buildRightPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(12, 6, 12, 12));

        p.add(buildNowPlayingPanel(), BorderLayout.NORTH);

        JSplitPane bottomSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                                                buildPlaylistPanel(), buildLogPanel());
        bottomSplit.setDividerLocation(360);
        bottomSplit.setDividerSize(4);
        bottomSplit.setBackground(BG);
        bottomSplit.setBorder(null);
        p.add(bottomSplit, BorderLayout.CENTER);
        return p;
    }
    private JPanel buildNowPlayingPanel() {
        JPanel card = new JPanel(new BorderLayout(14, 0));
        card.setBackground(SURFACE);
        card.setBorder(new CompoundBorder(
            new LineBorder(BORDER, 1, true),
            new EmptyBorder(16, 16, 16, 16)));
        card.setPreferredSize(new Dimension(0, 220));
        lblArtwork = new JLabel("", SwingConstants.CENTER);
        lblArtwork.setFont(new Font("SansSerif", Font.PLAIN, 32));
        lblArtwork.setForeground(ACCENT);
        lblArtwork.setPreferredSize(new Dimension(80, 80));
        lblArtwork.setOpaque(true);
        lblArtwork.setBackground(SURFACE2);
        lblArtwork.setBorder(new LineBorder(BORDER, 1, true));
        lblNowTitle  = metaLabel("Selecciona una pista...", TEXT, 16, Font.BOLD);
        lblNowArtist = metaLabel("", MUTED, 12, Font.PLAIN);
        lblNowType   = metaLabel("", ACCENT, 10, Font.BOLD);
        lblNowDevice = metaLabel("", ACCENT3, 10, Font.BOLD);

        JPanel metaTop = new JPanel(new BorderLayout(0, 4));
        metaTop.setOpaque(false);
        metaTop.add(lblNowTitle,  BorderLayout.NORTH);
        metaTop.add(lblNowArtist, BorderLayout.CENTER);
        JPanel tagsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        tagsRow.setOpaque(false);
        tagsRow.add(lblNowType); tagsRow.add(lblNowDevice);
        metaTop.add(tagsRow, BorderLayout.SOUTH);
        vizPanel = buildVisualizerPanel();
        progressBar = new JProgressBar(0, 100);
        progressBar.setValue(0);
        styleProgressBar(progressBar);
        lblElapsed  = metaLabel("0:00", MUTED, 10, Font.PLAIN);
        lblDuration = metaLabel("0:00", MUTED, 10, Font.PLAIN);
        JPanel progRow = new JPanel(new BorderLayout(4, 0));
        progRow.setOpaque(false);
        progRow.add(lblElapsed, BorderLayout.WEST);
        progRow.add(progressBar, BorderLayout.CENTER);
        progRow.add(lblDuration, BorderLayout.EAST);
        JPanel ctrl = buildControls();

        JPanel right = new JPanel(new BorderLayout(0, 6));
        right.setOpaque(false);
        right.add(metaTop, BorderLayout.NORTH);
        right.add(vizPanel, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.setOpaque(false);
        bottom.add(progRow, BorderLayout.NORTH);
        bottom.add(ctrl, BorderLayout.CENTER);
        right.add(bottom, BorderLayout.SOUTH);

        card.add(lblArtwork, BorderLayout.WEST);
        card.add(right,      BorderLayout.CENTER);
        return card;
    }

    private JPanel buildVisualizerPanel() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                int barW = Math.max(2, (w - VIZ_BARS * 2) / VIZ_BARS);
                int gap  = 2;
                for (int i = 0; i < VIZ_BARS; i++) {
                    int bh = isPlaying ? Math.max(3, vizHeights[i]) : 3;
                    float t = (float) i / VIZ_BARS;
                    Color c = blend(ACCENT, ACCENT2, t);
                    g2.setColor(c);
                    int x = i * (barW + gap);
                    g2.fillRoundRect(x, h - bh, barW, bh, 2, 2);
                }
                g2.dispose();
            }
            private Color blend(Color a, Color b, float t) {
                return new Color(
                    (int)(a.getRed()   + t*(b.getRed()   - a.getRed())),
                    (int)(a.getGreen() + t*(b.getGreen() - a.getGreen())),
                    (int)(a.getBlue()  + t*(b.getBlue()  - a.getBlue())));
            }
        };
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(0, 36));
        return p;
    }

    private JPanel buildControls() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        p.setOpaque(false);

        btnShuffle = ctrlBtn("", false);
        btnPrev    = ctrlBtn("", false);
        btnPlay    = new JButton("") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, ACCENT, getWidth(), getHeight(), ACCENT2);
                g2.setPaint(gp);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        stylePlayBtn(btnPlay, 52);
        btnNext   = ctrlBtn("", false);
        btnRepeat = ctrlBtn("", false);

        btnShuffle.addActionListener(e -> toggleShuffle());
        btnPrev.addActionListener(e   -> prevTrack());
        btnPlay.addActionListener(e   -> togglePlay());
        btnNext.addActionListener(e   -> nextTrack());
        btnRepeat.addActionListener(e -> toggleRepeat());

        p.add(btnShuffle); p.add(btnPrev); p.add(btnPlay);
        p.add(btnNext);    p.add(btnRepeat);
        return p;
    }
    private JPanel buildPlaylistPanel() {
        JPanel card = card("  LISTA DE REPRODUCCIN");
        listModel = new DefaultListModel<>();
        playlistView = new JList<>(listModel);
        playlistView.setBackground(SURFACE2);
        playlistView.setForeground(TEXT);
        playlistView.setFont(FONT_BODY);
        playlistView.setSelectionBackground(new Color(ACCENT.getRed(), ACCENT.getGreen(), ACCENT.getBlue(), 50));
        playlistView.setSelectionForeground(TEXT);
        playlistView.setCellRenderer(new TrackCellRenderer());
        playlistView.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int i = playlistView.locationToIndex(e.getPoint());
                    if (i >= 0) selectTrack(i);
                }
            }
        });

        JScrollPane scroll = darkScroll(playlistView);
        card.add(scroll, BorderLayout.CENTER);
        JButton btnDel = new JButton("Eliminar seleccionada");
        btnDel.setFont(FONT_SMALL);
        btnDel.setForeground(ACCENT2);
        btnDel.setBackground(SURFACE2);
        btnDel.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(5, 10, 5, 10)));
        btnDel.setFocusPainted(false);
        btnDel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDel.addActionListener(e -> deleteSelected());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 5));
        south.setOpaque(false);
        south.add(btnDel);
        card.add(south, BorderLayout.SOUTH);
        return card;
    }
    private JPanel buildLogPanel() {
        JPanel card = card("  REGISTRO DE PATRONES");
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setBackground(new Color(13, 13, 20));
        logArea.setForeground(TEXT);
        logArea.setFont(FONT_MONO);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        JScrollPane scroll = darkScroll(logArea);
        card.add(scroll, BorderLayout.CENTER);
        appendLog("SISTEMA", "StreamBridge inicializado.");
        appendLog("Bridge",  "Dispositivos registrados: " + devices.size());
        appendLog("Adapter", "LegacyPlayerAdapter listo.");
        return card;
    }

    private void changeDevice(int idx) {
        String msg = devices.selectDevice(idx);
        OutputDevice dev = devices.getSelected();
        for (Track t : playlist.getTracks()) {
            if (!t.isAdapted() && t.getBridge() != null) {
                t.getBridge().setDevice(dev);
            }
        }
        appendLog("Bridge", msg);
        if (playlist.getCurrentTrack() != null) updateNowPlayingUI(playlist.getCurrentTrack());
    }

    private void selectTrack(int idx) {
        stopPlayback();
        playlist.setCurrentIndex(idx);
        elapsed = 0;
        updateNowPlayingUI(playlist.getCurrentTrack());
        updatePlaylistUI();
        startPlayback();
    }

    private void togglePlay() {
        if (playlist.isEmpty()) return;
        if (playlist.getCurrentIndex() < 0) { selectTrack(0); return; }
        if (isPlaying) stopPlayback(); else startPlayback();
    }

    private void startPlayback() {
        Track t = playlist.getCurrentTrack();
        if (t == null) return;
        isPlaying = true;
        btnPlay.setText("");

        String result = t.play();
        appendLog(t.isAdapted() ? "Adapter" : "Bridge", result);

        updateNowPlayingUI(t);
        updatePlaylistUI();
        playTimer.start();
        vizTimer.start();
    }

    private void stopPlayback() {
        if (!isPlaying) return;
        isPlaying = false;
        btnPlay.setText("");
        playTimer.stop();
        vizTimer.stop();
        Arrays.fill(vizHeights, 3);
        vizPanel.repaint();
        Track t = playlist.getCurrentTrack();
        if (t != null) {
            String msg = t.pause();
            appendLog(t.isAdapted() ? "Adapter" : "Bridge", msg);
        }
        updatePlaylistUI();
    }

    private void nextTrack() {
        stopPlayback();
        int next = playlist.nextIndex();
        if (next < 0) return;
        playlist.setCurrentIndex(next);
        elapsed = 0;
        updateNowPlayingUI(playlist.getCurrentTrack());
        startPlayback();
    }

    private void prevTrack() {
        stopPlayback();
        if (elapsed > 3) {
            elapsed = 0;
            progressBar.setValue(0);
            lblElapsed.setText("0:00");
            startPlayback(); return;
        }
        int prev = playlist.prevIndex();
        if (prev < 0) return;
        playlist.setCurrentIndex(prev);
        elapsed = 0;
        updateNowPlayingUI(playlist.getCurrentTrack());
        startPlayback();
    }

    private void toggleShuffle() {
        playlist.toggleShuffle();
        btnShuffle.setForeground(playlist.isShuffle() ? ACCENT3 : TEXT);
        appendLog("Sistema", "Shuffle " + (playlist.isShuffle() ? "activado" : "desactivado"));
    }

    private void toggleRepeat() {
        playlist.toggleRepeat();
        btnRepeat.setForeground(playlist.isRepeat() ? ACCENT3 : TEXT);
        appendLog("Sistema", "Repeat " + (playlist.isRepeat() ? "activado" : "desactivado"));
    }

    private void addTrack() {
        String title  = inTitle.getText().trim();
        String artist = inArtist.getText().trim();
        if (title.isEmpty()) {
            appendLog("Error", "El ttulo no puede estar vaco.");
            return;
        }
        int dur = (Integer) spnDuration.getValue();
        OutputDevice dev = devices.getSelected();
        int typeIdx = typeCombo.getSelectedIndex();
        Track track;

        switch (typeIdx) {
            case 0 -> {
                String genre = inGenre.getText().trim().isEmpty() ? "Sin gnero" : inGenre.getText().trim();
                int bpm = 120;
                try { bpm = Integer.parseInt(inExtra.getText().trim()); } catch (NumberFormatException ignored) {}
                track = new Track(new Song(dev, title, artist.isEmpty()?"Desconocido":artist, genre, dur, bpm, volSlider.getValue()));
                appendLog("Bridge", "[Bridge] Nueva Cancin: \"" + title + "\" | " + genre);
            }
            case 1 -> {
                int ep = 1;
                try { ep = Integer.parseInt(inExtra.getText().trim()); } catch (NumberFormatException ignored) {}
                String desc = inGenre.getText().trim().isEmpty() ? "Sin descripcin" : inGenre.getText().trim();
                track = new Track(new Podcast(dev, title, artist.isEmpty()?"Sin host":artist, ep, desc, dur, volSlider.getValue()));
                appendLog("Bridge", "[Bridge] Nuevo Podcast: \"" + title + "\" Ep." + ep);
            }
            default -> {
                LegacyPlayer legacy = new LegacyPlayer(title, dur);
                LegacyPlayerAdapter adapted = new LegacyPlayerAdapter(legacy, artist.isEmpty()?"Legacy Artist":artist);
                track = new Track(adapted);
                appendLog("Adapter", "[Adapter] Fuente legacy adaptada: \"" + title + "\"");
            }
        }

        playlist.addTrack(track);
        updatePlaylistUI();
        inTitle.setText(""); inArtist.setText(""); inGenre.setText(""); inExtra.setText("");
        spnDuration.setValue(180);
    }

    private void deleteSelected() {
        int idx = playlistView.getSelectedIndex();
        if (idx < 0) return;
        String title = playlist.getTracks().get(idx).getTitle();
        if (playlist.getCurrentIndex() == idx) stopPlayback();
        playlist.removeTrack(idx);
        if (playlist.getCurrentIndex() >= playlist.size()) playlist.setCurrentIndex(playlist.size() - 1);
        updatePlaylistUI();
        appendLog("Sistema", "Pista eliminada: \"" + title + "\"");
    }
    private void tickPlayback() {
        Track t = playlist.getCurrentTrack();
        if (t == null || !isPlaying) return;
        elapsed++;
        int total = t.getDurationSec();
        if (elapsed >= total) {
            if (playlist.isRepeat()) { elapsed = 0; return; }
            nextTrack(); return;
        }
        int pct = (int)((elapsed / (double) total) * 100);
        progressBar.setValue(pct);
        lblElapsed.setText(fmtTime(elapsed));
    }

    private void tickVisualizer() {
        if (!isPlaying) return;
        for (int i = 0; i < VIZ_BARS; i++) {
            int target = rng.nextInt(34) + 3;
            vizHeights[i] = (vizHeights[i] * 3 + target) / 4;
        }
        vizPanel.repaint();
    }
    private void updateNowPlayingUI(Track t) {
        if (t == null) return;
        lblNowTitle.setText(t.getTitle());
        lblNowArtist.setText(t.getArtist());
        lblNowType.setText(" " + t.getEmoji() + " " + t.getContentType() + " ");
        lblNowDevice.setText(" " + devices.getSelected().getDeviceName() + " ");
        lblDuration.setText(t.formatDuration());
        lblElapsed.setText("0:00");
        progressBar.setValue(0);
        lblArtwork.setText(t.getEmoji());
    }

    private void updatePlaylistUI() {
        listModel.clear();
        List<Track> tracks = playlist.getTracks();
        for (int i = 0; i < tracks.size(); i++) {
            Track t = tracks.get(i);
            String marker = (i == playlist.getCurrentIndex() && isPlaying) ? " " : (i+1) + ". ";
            listModel.addElement(marker + t.getEmoji() + "  " + t.getTitle()
                + "  [" + t.getArtist() + "]  " + t.formatDuration()
                + (t.isAdapted() ? "  Adapted" : ""));
        }
    }

    private void updateFormFields() {
        int idx = typeCombo.getSelectedIndex();
        inGenre.setVisible(true);
        switch (idx) {
            case 0 -> {
                inGenre.setToolTipText("Gnero");
                inGenre.putClientProperty("placeholder", "Gnero (ej: Rock)");
                lblExtra.setText("BPM:");
                inExtra.setText("120");
            }
            case 1 -> {
                inGenre.setToolTipText("Descripcin");
                inGenre.putClientProperty("placeholder", "Descripcin breve...");
                lblExtra.setText("Episodio #:");
                inExtra.setText("1");
            }
            default -> {
                inGenre.setVisible(false);
                lblExtra.setText("(sin campos extra)");
                inExtra.setVisible(false);
            }
        }
        inExtra.setVisible(idx != 2);
    }

    private void appendLog(String tag, String msg) {
        SwingUtilities.invokeLater(() -> {
            String time = new java.text.SimpleDateFormat("HH:mm:ss").format(new Date());
            logArea.append("[" + time + "] [" + tag + "] " + msg + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }
    private void loadDefaults() {
        OutputDevice dev = devices.getSelected();
        playlist.addTrack(new Track(new Song(dev, "Blinding Lights", "The Weeknd", "Synthpop", 200, 115, 70)));
        playlist.addTrack(new Track(new Podcast(dev, "Entiende Tu Mente", "Molo & Urra", 148, "Gestin emocional en el trabajo", 2400, 65)));
        playlist.addTrack(new Track(new Song(dev, "Bohemian Rhapsody", "Queen", "Rock Clsico", 354, 72, 80)));
        LegacyPlayerAdapter legacy = new LegacyPlayerAdapter(new LegacyPlayer("Hotel California", 391), "Eagles");
        playlist.addTrack(new Track(legacy));
        updatePlaylistUI();
    }

    private JPanel card(String title) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(SURFACE);
        p.setBorder(new CompoundBorder(
            new LineBorder(BORDER, 1, true),
            new EmptyBorder(14, 14, 14, 14)));
        JLabel lbl = new JLabel(title);
        lbl.setFont(FONT_SMALL.deriveFont(Font.BOLD));
        lbl.setForeground(MUTED);
        lbl.setBorder(new MatteBorder(0, 0, 1, 0, BORDER));
        lbl.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, BORDER), new EmptyBorder(0, 0, 8, 0)));
        p.add(lbl, BorderLayout.NORTH);
        return p;
    }

    private JLabel sectionBadge(String text, Color col) {
        JLabel l = pill(text, col);
        l.setBorder(new EmptyBorder(0, 0, 6, 0));
        return l;
    }

    private JLabel metaLabel(String text, Color col, int size, int style) {
        JLabel l = new JLabel(text);
        l.setForeground(col);
        l.setFont(FONT_BODY.deriveFont(style, size));
        return l;
    }

    private JTextField styledField(String placeholder) {
        JTextField f = new JTextField();
        f.setBackground(SURFACE2); f.setForeground(TEXT); f.setCaretColor(TEXT);
        f.setFont(FONT_BODY);
        f.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(5, 8, 5, 8)));
        f.setToolTipText(placeholder);
        return f;
    }

    private JComboBox<String> styledCombo(String[] items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setBackground(SURFACE2); c.setForeground(TEXT); c.setFont(FONT_BODY);
        ((JComponent) c.getRenderer()).setOpaque(true);
        return c;
    }

    private JSpinner styledSpinner(int val, int min, int max) {
        JSpinner s = new JSpinner(new SpinnerNumberModel(val, min, max, 10));
        s.getEditor().getComponent(0).setBackground(SURFACE2);
        ((JComponent) s.getEditor().getComponent(0)).setForeground(TEXT);
        s.setBackground(SURFACE2); s.setForeground(TEXT);
        return s;
    }

    private JPanel labeledField(String lbl, JComponent field) {
        return labeledField(new JLabel(lbl), field);
    }

    private JPanel labeledField(JLabel lbl, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(6, 0));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        lbl.setForeground(MUTED); lbl.setFont(FONT_SMALL);
        lbl.setPreferredSize(new Dimension(90, 20));
        p.add(lbl, BorderLayout.WEST);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private JButton ctrlBtn(String text, boolean active) {
        JButton b = new JButton(text);
        b.setForeground(active ? ACCENT3 : TEXT);
        b.setBackground(SURFACE2);
        b.setFont(FONT_BODY.deriveFont(14f));
        b.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(6, 10, 6, 10)));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void stylePlayBtn(JButton b, int size) {
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setForeground(Color.WHITE);
        b.setFont(FONT_BODY.deriveFont(16f));
        b.setPreferredSize(new Dimension(size, size));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void styleSlider(JSlider s) {
        s.setBackground(SURFACE);
        s.setForeground(ACCENT);
        s.setOpaque(false);
    }

    private void styleProgressBar(JProgressBar pb) {
        pb.setStringPainted(false);
        pb.setBackground(BORDER);
        pb.setForeground(ACCENT);
        pb.setBorderPainted(false);
        pb.setPreferredSize(new Dimension(0, 5));
        pb.setUI(new BasicProgressBarUI() {
            @Override protected Color getSelectionForeground() { return ACCENT; }
            @Override protected Color getSelectionBackground() { return BORDER; }
        });
    }

    private JScrollPane darkScroll(JComponent c) {
        JScrollPane s = new JScrollPane(c);
        s.setBorder(null);
        s.getViewport().setBackground(c.getBackground());
        s.setBackground(c.getBackground());
        s.getVerticalScrollBar().setBackground(SURFACE2);
        s.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor     = BORDER;
                trackColor     = SURFACE2;
            }
            @Override protected JButton createDecreaseButton(int o) { return zeroButton(); }
            @Override protected JButton createIncreaseButton(int o) { return zeroButton(); }
            private JButton zeroButton() {
                JButton b = new JButton(); b.setPreferredSize(new Dimension(0,0)); return b;
            }
        });
        return s;
    }

    private String fmtTime(int s) { return String.format("%d:%02d", s/60, s%60); }
    class TrackCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                                                       int index, boolean isSelected, boolean cellHasFocus) {
            JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            l.setBackground(isSelected ? new Color(ACCENT.getRed(), ACCENT.getGreen(), ACCENT.getBlue(), 60) : SURFACE2);
            l.setForeground(index == playlist.getCurrentIndex() ? ACCENT3 : TEXT);
            l.setFont(FONT_BODY);
            l.setBorder(new EmptyBorder(6, 10, 6, 10));
            return l;
        }
    }
    class GradientButton extends JButton {
        GradientButton(String text) {
            super(text);
            setForeground(Color.WHITE);
            setFont(FONT_BODY.deriveFont(Font.BOLD));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(240, 36));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            GradientPaint gp = new GradientPaint(0, 0, ACCENT, getWidth(), 0, ACCENT2);
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException ignored) {}
        SwingUtilities.invokeLater(StreamBridgeApp::new);
    }
}



