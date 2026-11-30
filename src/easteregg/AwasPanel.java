package easteregg;

import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.ExecutionException;
import javax.imageio.ImageIO;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.*;

final class AwasPanel extends JPanel {
    private static final Path ASSETS = Paths.get("resources", "easteregg");
    private static final Color BACKGROUND = new Color(13, 28, 45);
    private static final long TRANSITION_NANOS = 480_000_000L;

    private final BufferedImage photo = readPhoto();
    private final JLabel audioStatus = new JLabel(" ", SwingConstants.CENTER);
    private final JComponent artwork;
    private final Timer transition;
    private Clip audio;
    private long animationStart;
    private int playback;
    private double progress;

    AwasPanel() {
        super(new BorderLayout(10, 10));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        artwork = new JPanel() {
            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                paintPhoto((Graphics2D) graphics, getWidth(), getHeight());
            }
        };
        artwork.setPreferredSize(new Dimension(480, 324));
        artwork.setBackground(BACKGROUND);
        artwork.getAccessibleContext().setAccessibleName("Gambar Awas Ada Sule");
        add(artwork, BorderLayout.CENTER);

        JLabel caption = new JLabel("AWAS ADA SULEEE! PRIKITIW!", SwingConstants.CENTER);
        caption.setForeground(new Color(255, 225, 114));
        caption.setFont(caption.getFont().deriveFont(Font.BOLD, 21f));
        audioStatus.setForeground(Color.WHITE);
        JPanel footer = new JPanel(new BorderLayout(6, 6));
        footer.setOpaque(false);
        footer.add(caption, BorderLayout.NORTH);
        footer.add(audioStatus, BorderLayout.CENTER);
        footer.add(MiniTools.button("Putar ulang", this::play), BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);

        transition = new Timer(16, event -> {
            double elapsed = Math.min(1.0, (System.nanoTime() - animationStart) / (double) TRANSITION_NANOS);
            progress = 1.0 - Math.pow(1.0 - elapsed, 3);
            artwork.repaint();
            if (elapsed == 1.0) {
                ((Timer) event.getSource()).stop();
            }
        });
        addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                if (isShowing()) {
                    play();
                } else {
                    stop();
                }
            }
        });
    }

    private void play() {
        stop();
        int request = playback;
        progress = 0;
        animationStart = System.nanoTime();
        artwork.repaint();
        transition.start();
        audioStatus.setText(" ");

        new SwingWorker<Clip, Void>() {
            @Override
            protected Clip doInBackground() throws Exception {
                Clip clip = AudioSystem.getClip();
                boolean loaded = false;
                try (AudioInputStream stream = AudioSystem.getAudioInputStream(ASSETS.resolve("awas.wav").toFile())) {
                    clip.open(stream);
                    loaded = true;
                    return clip;
                } finally {
                    if (!loaded) {
                        clip.close();
                    }
                }
            }

            @Override
            protected void done() {
                try {
                    Clip clip = get();
                    if (request == playback && isShowing()) {
                        audio = clip;
                        audio.start();
                    } else {
                        clip.close();
                    }
                } catch (ExecutionException | IllegalStateException ex) {
                    if (request == playback && isShowing()) {
                        audioStatus.setText("Audio tidak bisa diputar di perangkat ini.");
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    private void stop() {
        playback++;
        transition.stop();
        if (audio != null) {
            audio.close();
            audio = null;
        }
    }

    private static BufferedImage readPhoto() {
        try {
            return ImageIO.read(ASSETS.resolve("sule.jpg").toFile());
        } catch (IOException ex) {
            return null;
        }
    }

    private void paintPhoto(Graphics2D graphics, int width, int height) {
        if (photo == null) {
            graphics.setColor(Color.WHITE);
            graphics.drawString("Gambar tidak tersedia.", 12, 24);
            return;
        }
        Graphics2D picture = (Graphics2D) graphics.create();
        try {
            double fit = Math.min(width / (double) photo.getWidth(), height / (double) photo.getHeight());
            double scale = (0.86 + 0.14 * progress) * fit;
            int imageWidth = (int) (photo.getWidth() * scale);
            int imageHeight = (int) (photo.getHeight() * scale);
            int left = (width - imageWidth) / 2;
            int top = (height - imageHeight) / 2 + (int) (24 * (1.0 - progress));
            picture.setComposite(AlphaComposite.SrcOver.derive((float) progress));
            picture.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            picture.drawImage(photo, left, top, imageWidth, imageHeight, null);
        } finally {
            picture.dispose();
        }
    }
}
