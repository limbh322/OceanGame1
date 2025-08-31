package oceongame;

import javax.sound.sampled.*;
import java.io.IOException;
import java.net.URL;
import java.util.*;

public class SoundPlayer {
    private Clip bgmClip;
    private FloatControl gainControl;
    private static boolean muted = false;

    // ✅ 存储播放中的音效
    private static final List<Clip> activeEffects = new ArrayList<>();

    public void playLoop(String filePath) {
        stop();

        if (muted) return;

        try {
            URL url = getClass().getResource(filePath);
            if (url == null) {
                System.err.println("❌ BGM file not found: " + filePath);
                return;
            }

            AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
            bgmClip = AudioSystem.getClip();
            bgmClip.open(audioIn);

            if (bgmClip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                gainControl = (FloatControl) bgmClip.getControl(FloatControl.Type.MASTER_GAIN);
                setVolume(0.8f);
            }

            bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
            bgmClip.start();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            e.printStackTrace();
        }
    }

    public void stop() {
        if (bgmClip != null && bgmClip.isRunning()) {
            bgmClip.stop();
        }
    }

    public void setVolume(float volume) {
        if (gainControl != null) {
            float min = gainControl.getMinimum();
            float max = gainControl.getMaximum();
            float gain = (max - min) * volume + min;
            gainControl.setValue(gain);
        }
    }

    public static void playOnce(String filePath) {
        if (muted) return;

        new Thread(() -> {
            try {
                URL url = SoundPlayer.class.getResource(filePath);
                if (url == null) {
                    System.err.println("❌ Sound effect file not found: " + filePath);
                    return;
                }

                AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
                Clip clip = AudioSystem.getClip();
                clip.open(audioIn);

                // ✅ 加入播放列表
                synchronized (activeEffects) {
                    activeEffects.add(clip);
                }

                clip.start();

                clip.addLineListener(event -> {
                    if (event.getType() == LineEvent.Type.STOP) {
                        clip.close();
                        synchronized (activeEffects) {
                            activeEffects.remove(clip);
                        }
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    // ✅ 停止所有正在播放的音效（非BGM）
    public static void stopAllEffects() {
        synchronized (activeEffects) {
            for (Clip clip : new ArrayList<>(activeEffects)) {
                clip.stop();
                clip.close();
            }
            activeEffects.clear();
        }
    }

    public static void setMuted(boolean mute) {
        muted = mute;
    }

    public static boolean isMuted() {
        return muted;
    }
}
