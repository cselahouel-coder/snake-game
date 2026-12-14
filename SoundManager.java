import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.SourceDataLine;

public class SoundManager {

    private static final int SAMPLE_RATE = 44100;

    public void playEat() {
        playSequence(new double[] {659.25, 880.0}, 80, 0.20);
    }

    public void playLevelUp() {
        playSequence(new double[] {523.25, 659.25, 783.99, 1046.5}, 110, 0.22);
    }

    public void playGameOver() {
        playSequence(new double[] {392.0, 329.63, 261.63, 196.0}, 170, 0.22);
    }

    private void playSequence(double[] frequencies, int durationMs, double volume) {
        Thread thread = new Thread(() -> {
            try {
                AudioFormat format = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, SAMPLE_RATE, 16, 1, 2, SAMPLE_RATE, false);
                DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
                if (!AudioSystem.isLineSupported(info)) {
                    return;
                }
                try (SourceDataLine line = (SourceDataLine) AudioSystem.getLine(info)) {
                    line.open(format);
                    line.start();
                    for (double frequency : frequencies) {
                        byte[] samples = generateTone(frequency, durationMs, volume);
                        line.write(samples, 0, samples.length);
                        line.drain();
                    }
                    line.stop();
                }
            } catch (Exception ignored) {
            }
        });
        thread.setDaemon(true);
        thread.setName("sound-manager");
        thread.start();
    }

    private byte[] generateTone(double frequency, int durationMs, double volume) {
        int sampleCount = (int) (SAMPLE_RATE * durationMs / 1000.0);
        byte[] bytes = new byte[sampleCount * 2];
        for (int i = 0; i < sampleCount; i++) {
            double time = (double) i / SAMPLE_RATE;
            double envelope = 1.0 - 0.35 * ((double) i / sampleCount);
            double sine = Math.sin(2 * Math.PI * frequency * time);
            int sample = (int) (volume * envelope * sine * Short.MAX_VALUE);
            bytes[i * 2] = (byte) (sample & 0xFF);
            bytes[i * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
        }
        return bytes;
    }
}
