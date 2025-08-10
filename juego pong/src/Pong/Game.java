package Pong;

import java.awt.BasicStroke;
import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.awt.image.BufferStrategy;

public class Game extends Canvas implements Runnable {

	private static final long serialVersionUID = 1L;

	public final static int WIDTH = 1000;
	public final static int HEIGHT = WIDTH * 9 / 16;

	public boolean running = false;
	private Thread gameThread;

	private Pelota pelota;
	private Paleta leftPaleta;
	private Paleta rightPaleta;


	public Game() {

		canvasSetup();

		new Ventana("The Pong", this);

		initialise();

		this.addKeyListener(new Botones(leftPaleta, rightPaleta));
		this.setFocusable(true);
	}

	private void initialise() {

		pelota = new Pelota();

		leftPaleta = new Paleta(Color.white, true);
		rightPaleta = new Paleta(Color.white, false);
	}

	private void canvasSetup() {
		this.setPreferredSize(new Dimension(WIDTH, HEIGHT));
		this.setMaximumSize(new Dimension(WIDTH, HEIGHT));
		this.setMinimumSize(new Dimension(WIDTH, HEIGHT));
	}

	public void run() {

		this.requestFocus();

		long lastTime = System.nanoTime();
		double amountOfTicks = 60.0;
		double ns = 1000000000 / amountOfTicks;
		double delta = 0;
		long timer = System.currentTimeMillis();
		int frames = 0;
		while (running) {
			long now = System.nanoTime();
			delta += (now - lastTime) / ns;
			lastTime = now;
			if (delta >= 1) {
				update();
				delta--;
				draw();
				frames++;
			}

			if (System.currentTimeMillis() - timer > 1000) {
				timer += 1000;
				frames = 0;
			}
		}

		stop();
	}

	public synchronized void start() {
		gameThread = new Thread(this);
		
		gameThread.start();
		running = true;
	}

	public void stop() {
		try {
			gameThread.join();
			running = false;
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}

	public void draw() {

		BufferStrategy buffer = this.getBufferStrategy();

		if (buffer == null) {
			this.createBufferStrategy(3);
			return;
		}

		Graphics g = buffer.getDrawGraphics();
		
		drawBackground(g);

		pelota.draw(g);
		leftPaleta.draw(g);
		rightPaleta.draw(g);

		g.dispose();
		buffer.show();
	}

	private void drawBackground(Graphics g) {

		g.setColor(Color.black);
		g.fillRect(0, 0, WIDTH, HEIGHT);

		g.setColor(Color.white);
		Graphics2D g2d = (Graphics2D) g;

		Stroke dashed = new BasicStroke(3, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[] { 10 }, 0);
		g2d.setStroke(dashed);
		g.drawLine(WIDTH / 2, 0, WIDTH / 2, HEIGHT);
	}

	public void update() {
		pelota.update(leftPaleta, rightPaleta);
		leftPaleta.update(pelota);
		rightPaleta.update(pelota);
	}

	public static int ensureRange(int value, int min, int max) {
		return Math.min(Math.max(value, min), max);
	}

	public static int sign(double d) {
		if (d <= 0)
			return -1;
		return 1;
	}

	public static void main(String[] args) {
		Game game = new Game();
		game.start();
	}
}
