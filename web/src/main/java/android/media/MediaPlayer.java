package android.media;

import android.content.Context;
import com.blackoutburst.pixelstarship.R;
import web.Platform;

/**
 * Android stand-in for the two looping tracks. isPlaying() is what the game asked for: the browser stays silent
 * until the first click, tap or key, and the page starts the wanted track then.
 */
public class MediaPlayer {
    private final String track;
    private boolean playing;

    private MediaPlayer(String track) {
        this.track = track;
    }

    public static MediaPlayer create(Context context, int id) {
        return new MediaPlayer(id == R.raw.menu ? "menu" : "game");
    }

    /** Both tracks always loop, which is all the game uses. */
    public void setLooping(boolean looping) {
    }

    public boolean isPlaying() {
        return playing;
    }

    public void start() {
        playing = true;
        Platform.get().playTrack(track);
    }

    public void pause() {
        playing = false;
        Platform.get().pauseTrack(track);
    }

    public void seekTo(int milliseconds) {
        Platform.get().seekTrack(track, milliseconds / 1000.0);
    }
}
