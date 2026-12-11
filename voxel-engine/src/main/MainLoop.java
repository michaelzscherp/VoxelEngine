package main;

import java.io.File;

import org.lwjgl.input.Keyboard;

import postProcessing.PostProcessing;
import renderEngine.DisplayManager;
import toolbox.Screenshot;
import world.DemoScene;
import world.ModelLoader;
import world.WorldManager;

/**
 * Options:
 *   --demo         staged god-ray scene with a scripted camera pan
 *   --capture=N    (with --demo) render N frames at a fixed 30 fps into capture/ and quit
 *   --start=S      (with --demo) start the pan at S seconds
 *   --view=M       initial view: 0 final, 1 without god rays, 2 occlusion mask, 3 god rays only
 * Keys: V cycles the views, F12 saves a screenshot, Esc quits.
 */
public class MainLoop {

	public static int timeSinceLastFrame = 0;
	private static boolean f12WasDown = false;
	private static boolean vWasDown = false;

	private static final float CAPTURE_FPS = 30;
	// Frames rendered before capturing, so the player has landed and the scene settled.
	private static final int WARM_UP_FRAMES = 60;

	public static void main(String[] args) {
		int captureFrames = 0;
		float demoTime = 0;
		int view = 0;
		for (String arg : args) {
			if (arg.equals("--demo")) {
				DemoScene.enabled = true;
			} else if (arg.startsWith("--capture=")) {
				captureFrames = Integer.parseInt(arg.substring(10));
			} else if (arg.startsWith("--start=")) {
				demoTime = Float.parseFloat(arg.substring(8));
			} else if (arg.startsWith("--view=")) {
				view = Integer.parseInt(arg.substring(7));
			}
		}
		boolean capturing = DemoScene.enabled && captureFrames > 0;

		long lastFrameTime = System.currentTimeMillis();
		DisplayManager.createDisplay();

		WorldManager wM = new WorldManager();
		PostProcessing.setViewMode(view);

		int frame = -WARM_UP_FRAMES;
		File captureDir = new File("capture");
		if (capturing) {
			captureDir.mkdirs();
		}

		while (!Keyboard.isKeyDown(Keyboard.KEY_ESCAPE)) {

			timeSinceLastFrame = (int) (System.currentTimeMillis() - lastFrameTime);
			lastFrameTime = System.currentTimeMillis();

			if (DemoScene.enabled) {
				if (capturing) {
					// Fixed time steps make the capture independent of the frame rate.
					timeSinceLastFrame = (int) (1000 / CAPTURE_FPS);
					if (frame > 0) {
						demoTime += 1 / CAPTURE_FPS;
					}
				} else {
					demoTime += timeSinceLastFrame / 1000f;
				}
				// Interactive demo: pan back and forth.
				float period = 2 * DemoScene.DURATION;
				float t = capturing ? demoTime : DemoScene.DURATION - Math.abs(DemoScene.DURATION - demoTime % period);
				wM.setDemoTime(t);
			}

			wM.updateWorld(timeSinceLastFrame);

			boolean v = Keyboard.isKeyDown(Keyboard.KEY_V);
			if (v && !vWasDown) {
				System.out.println("View: " + PostProcessing.nextViewMode());
			}
			vWasDown = v;

			// F12: save a screenshot (edge-triggered, once per key press)
			boolean f12 = Keyboard.isKeyDown(Keyboard.KEY_F12);
			if (f12 && !f12WasDown) {
				Screenshot.save();
			}
			f12WasDown = f12;

			if (capturing) {
				if (frame >= 0) {
					Screenshot.save(new File(captureDir, String.format("frame_%04d.png", frame)));
				}
				if (++frame >= captureFrames) {
					break;
				}
			}

			DisplayManager.updateDisplay();
		}

		ModelLoader.cleanUp();
		wM.cleanUp();
		DisplayManager.closeDisplay();

	}

}
