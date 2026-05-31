package engine;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class InputHandler extends KeyAdapter {
    public boolean up, down, left, right;
    public boolean enter, escape;
    public boolean key1, key2, key3;

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_W)      up     = true;
        if (code == KeyEvent.VK_S)      down   = true;
        if (code == KeyEvent.VK_A)      left   = true;
        if (code == KeyEvent.VK_D)      right  = true;
        if (code == KeyEvent.VK_ENTER)  enter  = true;
        if (code == KeyEvent.VK_ESCAPE) escape = true;
        if (code == KeyEvent.VK_1)      key1   = true;
        if (code == KeyEvent.VK_2)      key2   = true;
        if (code == KeyEvent.VK_3)      key3   = true;
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_W)      up     = false;
        if (code == KeyEvent.VK_S)      down   = false;
        if (code == KeyEvent.VK_A)      left   = false;
        if (code == KeyEvent.VK_D)      right  = false;
        if (code == KeyEvent.VK_ENTER)  enter  = false;
        if (code == KeyEvent.VK_ESCAPE) escape = false;
        if (code == KeyEvent.VK_1)      key1   = false;
        if (code == KeyEvent.VK_2)      key2   = false;
        if (code == KeyEvent.VK_3)      key3   = false;
    }
}