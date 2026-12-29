package app;
import javax.swing.JFrame;
import view.GamePanel;

public class Game {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Pacman Data Structure Edition");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.setSize(1100, 1000);
        frame.add(new GamePanel());
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
} 