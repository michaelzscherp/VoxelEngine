package main;

import java.util.Random;
import org.lwjgl.input.Keyboard;
import org.lwjgl.util.vector.Vector3f;
import entities.Camera;
import renderEngine.DisplayManager;
import toolbox.Screenshot;
import world.ModelLoader;
import world.WorldManager;

public class MainLoop {

	public static int seed;
	public static Random random;
	private static boolean f12WasDown = false;
	public static int timeSinceLastFrame;

	public static void main(String[] args) {
		random = new Random();
		seed = 12; // random.nextInt(2147483647);

		long lastFrameTime = System.currentTimeMillis();

		DisplayManager.createDisplay();

		Camera camera = new Camera(new Vector3f(500, 0, 500));

		WorldManager wM = new WorldManager(camera);

		while (!Keyboard.isKeyDown(Keyboard.KEY_ESCAPE)) {

			timeSinceLastFrame = (int) (System.currentTimeMillis() - lastFrameTime);
			lastFrameTime = System.currentTimeMillis();

			wM.updateWorld(camera);

			camera.move(timeSinceLastFrame, wM);

			// F12: save a screenshot (edge-triggered, once per key press)
			boolean f12 = Keyboard.isKeyDown(Keyboard.KEY_F12);
			if (f12 && !f12WasDown) {
				Screenshot.save();
			}
			f12WasDown = f12;

			DisplayManager.updateDisplay();

		}
		
		System.out.println("-----------------");
		System.out.println("----CLOSED-------");
		System.out.println("-----------------");
		System.out.println("--WORLDNUMBER: " + seed);
		ModelLoader.cleanUp();
		wM.cleanUp();
		DisplayManager.closeDisplay();
	}

	private static void fps(int timeSinceLastFrame) {
		System.out.println("----FPS------------");
		float fpsNumber = 1000f / timeSinceLastFrame;
		System.out.println("FPS: " + fpsNumber);
		System.out.println("Delay: " + timeSinceLastFrame);
		System.out.println("--------------------");
		System.out.println("--------------------");
	}

}
