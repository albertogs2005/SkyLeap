import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class PlayerControls extends KeyAdapter {
    private Player player;
    
    public PlayerControls(Player player) {
        this.player = player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE && player != null) {
            GameLoop.startGame();
            player.jump();
            AudioManager.playJumpSound();
        }

        if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
            GameLoop.pauseGame(); // llamamos a un nuevo método
        }
    }


    

}
