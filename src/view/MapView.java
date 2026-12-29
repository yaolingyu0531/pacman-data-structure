package view;

import model.Map;
import java.awt.*;

public class MapView {
    private Map map;
    public MapView(Map map) {
        this.map = map;
    }
    public void draw(Graphics g) {
        map.draw(g);
    }
} 