package com.androiddoctor.app;

import android.content.Context;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;

public class SpeakerCleaner {

    public interface Callback {
        void onProgress(int secondsLeft);
        void onFinished();
    }

    private Thread worker;
    private volatile boolean running = false;

    public boolean isRunning() {
        return running;
    }

    public void start(final Context context, final int durationSeconds, final Callback callback) {
        if (running) return;
        running = true;

        worker = new Thread(new Runnable() {
            @Override
            public void run() {
                AudioTrack track = null;
                try {
                    AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
                    if (am != null) {
                        int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                        am.setStreamVolume(AudioManager.STREAM_MUSIC, max, 0);
                    }

                    int sampleRate = 44100;
                    int bufferSize = AudioTrack.getMinBufferSize(
                            sampleRate,
                            AudioFormat.CHANNEL_OUT_MONO,
                            AudioFormat.ENCODING_PCM_16BIT);
                    if (bufferSize < 4096) bufferSize = 4096;

                    track = new AudioTrack(
                            AudioManager.STREAM_MUSIC,
                            sampleRate,
                            AudioFormat.CHANNEL_OUT_MONO,
                            AudioFormat.ENCODING_PCM_16BIT,
                            bufferSize,
                            AudioTrack.MODE_STREAM);

                    short[] chunk = new short[bufferSize / 2];
                    double freq = 165.0; // Low-frequency acoustic wave to eject dust/water
                    double phase = 0.0;
                    long totalSamples = (long) sampleRate * durationSeconds;
                    long written = 0;
                    int lastSec = durationSeconds;

                    track.play();
                    while (running && written < totalSamples) {
                        for (int i = 0; i < chunk.length; i++) {
                            double sample = Math.sin(phase);
                            // Gentle pulse modulation for better vibration
                            double env = ((written + i) % (sampleRate / 2) < (sampleRate / 3)) ? 1.0 : 0.35;
                            chunk[i] = (short) (sample * env * Short.MAX_VALUE * 0.92);
                            phase += (2.0 * Math.PI * freq) / sampleRate;
                            if (phase >= 2.0 * Math.PI) phase -= 2.0 * Math.PI;
                        }
                        int count = track.write(chunk, 0, chunk.length);
                        if (count <= 0) break;
                        written += count;

                        int secLeft = (int) Math.ceil((totalSamples - written) / (double) sampleRate);
                        if (secLeft < 0) secLeft = 0;
                        if (secLeft != lastSec && callback != null) {
                            lastSec = secLeft;
                            callback.onProgress(secLeft);
                        }
                    }
                } catch (Throwable ignored) {
                } finally {
                    running = false;
                    if (track != null) {
                        try { track.stop(); } catch (Exception ignored) {}
                        try { track.release(); } catch (Exception ignored) {}
                    }
                    if (callback != null) {
                        callback.onFinished();
                    }
                }
            }
        });
        worker.start();
    }

    public void stop() {
        running = false;
    }
}
