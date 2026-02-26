package games;

import javax.swing.JFrame;
import javax.swing.WindowConstants;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Color;
import java.awt.geom.AffineTransform;
import javax.swing.JPanel;
import javax.imageio.ImageIO;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;

/**
 *
 * @author HYPERPC
 */
public class Games extends JFrame {
    private static Games game;
    private static long last_frame_time;
    private static Image sergeantJames;
    private static Image ice;
    
    // Переменные для сержанта
    private static float sergeant_x = 150;
    private static float sergeant_y = 100;
    private static final int SERGEANT_WIDTH = 650;
    private static final int SERGEANT_HEIGHT = 450;
    
    // Список для хранения кусков льда
    private static ArrayList<IcePiece> icePieces = new ArrayList<>();
    private static Random random = new Random();
    private static float iceSpawnTimer = 0f;
    private static final float ICE_SPAWN_INTERVAL = 1.0f;

    // Класс для куска льда с улучшенной физикой
    private static class IcePiece {
        float x, y;
        float speedY;
        float speedX;
        float rotation;
        float rotationSpeed;
        float size;
        float swingPhase; // Фаза колебаний
        
        IcePiece(float startX, float startY) {
            x = startX;
            y = startY;
            speedY = 80 + random.nextFloat() * 70;
            speedX = -20 + random.nextFloat() * 40; // Начальная горизонтальная скорость
            rotation = random.nextFloat() * 360;
            rotationSpeed = -80 + random.nextFloat() * 160;
            size = 0.6f + random.nextFloat() * 0.8f;
            swingPhase = random.nextFloat() * 100;
        }
        
        void update(float deltaTime) {
            // Движение вниз с ускорением (гравитация)
            speedY += 50 * deltaTime;
            y += speedY * deltaTime;
            
            // Горизонтальное движение с затуханием
            speedX *= 0.98f;
            x += speedX * deltaTime;
            
            // Вращение
            rotation += rotationSpeed * deltaTime;
            
            // Колебания из стороны в сторону
            swingPhase += 2 * deltaTime;
            x += Math.sin(swingPhase) * 15 * deltaTime;
        }
        
        boolean isOutOfScreen() {
            return y > 650 || x < -50 || x > 950;
        }
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws IOException {
        // Загрузка изображений
        sergeantJames = ImageIO.read(Games.class.getResourceAsStream("sergeantJames.png"));
        ice = ImageIO.read(Games.class.getResourceAsStream("ice.png"));
        
        game = new Games();
        game.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        game.setLocation(200, 50);
        game.setSize(900, 600);
        game.setResizable(false);
        last_frame_time = System.nanoTime();
        GameField game_field = new GameField();
        game.add(game_field);
        game.setVisible(true);
    }
    
    public static void onRepaint(Graphics g) {
        long current_time = System.nanoTime();
        float delta_time = (current_time - last_frame_time) * 0.000000001f;
        last_frame_time = current_time;
        
        Graphics2D g2d = (Graphics2D) g;
        
        // Очищаем экран
        g2d.setColor(new Color(240, 240, 255)); // Светло-голубой фон
        g2d.fillRect(0, 0, 900, 600);
        
        // Рисуем сержанта
        drawSergeant(g2d);
        
        // Обновляем таймер спавна льда
        updateIceSpawning(delta_time);
        
        // Обновляем и рисуем куски льда
        updateIcePieces(delta_time);
        drawIcePieces(g2d);
    }
    
    private static void drawSergeant(Graphics2D g2d) {
        // Рисуем сержанта
        g2d.drawImage(sergeantJames, (int)sergeant_x, (int)sergeant_y, 
                     SERGEANT_WIDTH, SERGEANT_HEIGHT, null);
    }
    
    private static void updateIceSpawning(float deltaTime) {
        iceSpawnTimer += deltaTime;
        
        if (iceSpawnTimer >= ICE_SPAWN_INTERVAL) {
            spawnIcePiece();
            iceSpawnTimer = 0f;
            
            // Случайно спавним несколько кусков сразу
            if (random.nextFloat() < 0.3f) {
                spawnIcePiece();
            }
        }
    }
    
    private static void spawnIcePiece() {
        float headCenterX = sergeant_x + SERGEANT_WIDTH / 2;
        float headY = sergeant_y + 40;
        float spawnX = headCenterX - 50 + random.nextFloat() * 100;
        
        icePieces.add(new IcePiece(spawnX, headY));
    }
    
    private static void updateIcePieces(float deltaTime) {
        for (int i = icePieces.size() - 1; i >= 0; i--) {
            IcePiece ice = icePieces.get(i);
            ice.update(deltaTime);
            
            if (ice.isOutOfScreen()) {
                icePieces.remove(i);
            }
        }
    }
    
    private static void drawIcePieces(Graphics2D g2d) {
        for (IcePiece icePiece : icePieces) {
            drawAdvancedIce(g2d, icePiece);
        }
    }
    
    private static void drawAdvancedIce(Graphics2D g2d, IcePiece icePiece) {
        AffineTransform originalTransform = g2d.getTransform();
        
        g2d.translate(icePiece.x, icePiece.y);
        g2d.rotate(Math.toRadians(icePiece.rotation));
        
        int baseSize = 45;
        int size = (int)(baseSize * icePiece.size);
        
        // Эффект прозрачности и блеска льда
        java.awt.Composite originalComposite = g2d.getComposite();
        
        // Основное изображение льда
        g2d.setComposite(java.awt.AlphaComposite.getInstance(
            java.awt.AlphaComposite.SRC_OVER, 0.9f));
        g2d.drawImage(ice, -size/2, -size/2, size, size, null);
        
        // Блеск на льду
        g2d.setComposite(java.awt.AlphaComposite.getInstance(
            java.awt.AlphaComposite.SRC_OVER, 0.4f));
        g2d.setColor(Color.WHITE);
        g2d.fillOval(-size/4, -size/3, size/3, size/6);
        
        g2d.setComposite(originalComposite);
        g2d.setTransform(originalTransform);
    }
    
    public static class GameField extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            onRepaint(g);
            repaint();
        }
    }
}