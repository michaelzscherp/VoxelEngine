package main;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.Display;

import renderEngine.DisplayManager;
import toolbox.Input;
import toolbox.Screenshot;
import world.DemoScript;
import world.WorldManager;

/**
 * Options:
 *   --demo         scripted session: sculpts a mountain with three brush sizes
 *   --capture=N    (with --demo) render N frames at a fixed 30 fps into capture/ and quit;
 *                  capture/cursor.csv lists the scripted cursor per frame
 * Keys: F12 saves a screenshot, Esc quits.
 */
public class MainLoop {

	private static boolean f12WasDown = false;
	public static int timeSinceLastFrame = 0;

	private static final float CAPTURE_FPS = 30;

	public static void main(String[] args) throws FileNotFoundException {
		int captureFrames = 0;
		for (String arg : args) {
			if (arg.equals("--demo")) {
				DemoScript.enabled = true;
			} else if (arg.startsWith("--capture=")) {
				captureFrames = Integer.parseInt(arg.substring(10));
			}
		}
		boolean capturing = DemoScript.enabled && captureFrames > 0;

		long lastFrameTime = System.currentTimeMillis();
		DisplayManager.createDisplay();

		WorldManager wM = new WorldManager();

		File captureDir = new File("capture");
		PrintWriter cursorLog = null;
		if (capturing) {
			captureDir.mkdirs();
			cursorLog = new PrintWriter(new File(captureDir, "cursor.csv"));
			cursorLog.println("frame,x,y,pressed,shift");
		}
		float demoTime = 0;
		int frame = 0;

		while (!Keyboard.isKeyDown(Keyboard.KEY_ESCAPE)) {

			timeSinceLastFrame = (int) (System.currentTimeMillis() - lastFrameTime);
			lastFrameTime = System.currentTimeMillis();

			Input.update();
			if (DemoScript.enabled) {
				// Fixed time steps make the capture independent of the frame rate.
				if (capturing) {
					demoTime = frame / CAPTURE_FPS;
					timeSinceLastFrame = (int) (1000 / CAPTURE_FPS);
				} else {
					demoTime = Math.min(demoTime + timeSinceLastFrame / 1000f, DemoScript.DURATION);
				}
				wM.setDemoTime(demoTime);
			}

			wM.updateWorld(timeSinceLastFrame);

			if (capturing) {
				Screenshot.save(new File(captureDir, String.format("frame_%04d.png", frame)));
				// Image coordinates: origin top left.
				cursorLog.println(frame + "," + Input.getMouseX() + "," + (Display.getHeight() - 1 - Input.getMouseY()) + ","
						+ (Input.isButtonDown(0) ? 1 : 0) + "," + (Input.isKeyDown(Keyboard.KEY_LSHIFT) ? 1 : 0));
				if (++frame >= captureFrames) {
					break;
				}
			}

			// F12: save a screenshot (edge-triggered, once per key press)
			boolean f12 = Keyboard.isKeyDown(Keyboard.KEY_F12);
			if (f12 && !f12WasDown) {
				Screenshot.save();
			}
			f12WasDown = f12;

			DisplayManager.updateDisplay();
		}

		if (cursorLog != null) {
			cursorLog.close();
		}
		wM.cleanUp();
		DisplayManager.closeDisplay();
	}

}
