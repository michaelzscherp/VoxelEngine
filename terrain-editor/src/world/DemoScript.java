package world;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.Display;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector3f;
import org.lwjgl.util.vector.Vector4f;

import entities.Camera;
import postProcessingEffects.mouseCircle.MouseCircle;
import renderEngine.MasterRenderer;
import toolbox.Input;
import toolbox.Maths;
import world.chunk.Chunk;

/**
 * Scripted editing session (start with --demo): selects the terrain and sculpts a mountain
 * range with three brush sizes while the camera orbits. A wide brush lays down the massif, a
 * medium one raises three peaks and carves a pass (Shift lowers), and a small one adds crags,
 * foothills and a spur. Height grows with how long the button is held. The script drives the
 * same input the mouse would, so the editor code runs unchanged.
 */
public class DemoScript {

	public static boolean enabled = false;
	public static final float DURATION = 15.5f; // seconds

	private static final float CENTER_X = -40, CENTER_Z = -60;

	// Keyframes {time, x, z}: where the cursor points on the terrain. Holds stay in place.
	private static final float[][] CURSOR = {
			{ 0, 380, 200 }, { 0.8f, -200, -80 },                    // glide in, select the terrain
			{ 1.7f, -200, -80 }, { 2.1f, 150, -60 }, { 2.6f, 150, -60 }, // wide: massif
			{ 3.2f, -60, -110 }, { 4.6f, -60, -110 },                // medium: main peak
			{ 5.0f, 180, -60 }, { 6.0f, 180, -60 },                  // medium: second peak
			{ 6.5f, -290, -40 }, { 7.4f, -290, -40 },                // medium: third peak
			{ 8.0f, 60, -50 }, { 8.6f, 60, -50 },                    // medium + Shift: pass
			{ 9.2f, -175, -80 }, { 9.65f, -175, -80 },               // small: crags on the ridge
			{ 9.8f, -10, -135 }, { 10.25f, -10, -135 },
			{ 10.45f, 240, 10 }, { 10.9f, 240, 10 },                 // small: spur
			{ 11.15f, -330, 80 }, { 11.6f, -330, 80 },               // small: foothills
			{ 11.75f, -260, 115 }, { 12.2f, -260, 115 },
			{ 12.4f, 40, 70 }, { 12.85f, 40, 70 },
			{ 13.6f, 330, 170 }, { DURATION, 330, 170 } };           // rest beside the range

	// Keyframes {time, radius}: brush size, shrinking between the phases.
	private static final float[][] RADIUS = { { 0, 360 }, { 2.6f, 360 }, { 3.2f, 140 }, { 8.6f, 140 }, { 9.2f, 50 }, { DURATION, 50 } };

	// Button holds {start, end, shift}: the terrain changes while the button is down.
	private static final float[][] HOLDS = { { 0.85f, 0.95f, 0 }, // the click that selects the terrain
			{ 1.2f, 1.7f, 0 }, { 2.1f, 2.6f, 0 },
			{ 3.2f, 4.6f, 0 }, { 5.0f, 6.0f, 0 }, { 6.5f, 7.4f, 0 }, { 8.0f, 8.6f, 1 },
			{ 9.2f, 9.65f, 0 }, { 9.8f, 10.25f, 0 }, { 10.45f, 10.9f, 0 }, { 11.15f, 11.6f, 0 }, { 11.75f, 12.2f, 0 },
			{ 12.4f, 12.85f, 0 } };

	/** Applies the script at time t: camera, brush radius and the input state. */
	public static void apply(float t, Chunk chunk, Camera camera) {
		placeCamera(t, camera);
		MouseCircle.radius = keyed(RADIUS, t, 1);

		float targetX = keyed(CURSOR, t, 1);
		float targetZ = keyed(CURSOR, t, 2);

		// The cursor sits on the current surface, so the pick under it hits the terrain there.
		Vector4f world = new Vector4f(targetX, chunk.getHeightAt(targetX, targetZ), targetZ, 1);
		Vector4f clip = Matrix4f.transform(MasterRenderer.getProjectionMatrix(), Matrix4f.transform(Maths.createViewMatrix(camera), world, null), null);
		int x = Math.round((clip.x / clip.w * 0.5f + 0.5f) * Display.getWidth());
		int y = Math.round((clip.y / clip.w * 0.5f + 0.5f) * Display.getHeight());

		if (t < 0.05f) {
			Input.setScripted(x, y, false, Keyboard.KEY_RETURN); // start with nothing selected
			return;
		}
		for (float[] hold : HOLDS) {
			if (t >= hold[0] && t < hold[1]) {
				if (hold[2] > 0) {
					Input.setScripted(x, y, true, Keyboard.KEY_LSHIFT);
				} else {
					Input.setScripted(x, y, true);
				}
				return;
			}
		}
		Input.setScripted(x, y, false);
	}

	private static void placeCamera(float t, Camera camera) {
		float yaw = -35 + 70 * smooth(t / DURATION);
		float distance = 700, height = 370;
		double radians = Math.toRadians(yaw);
		// Forward is (sin yaw, -cos yaw); the camera stands behind the range center.
		Vector3f position = new Vector3f((float) (CENTER_X - Math.sin(radians) * distance), height,
				(float) (CENTER_Z + Math.cos(radians) * distance));
		float pitch = (float) Math.toDegrees(Math.atan2(height - 90, distance));
		camera.setView(position, yaw, pitch);
	}

	/** Smoothly interpolated value of column `column` between the keyframes around t. */
	private static float keyed(float[][] keys, float t, int column) {
		for (int i = 1; i < keys.length; i++) {
			if (t <= keys[i][0]) {
				float f = (t - keys[i - 1][0]) / (keys[i][0] - keys[i - 1][0]);
				return keys[i - 1][column] + (keys[i][column] - keys[i - 1][column]) * smooth(f);
			}
		}
		return keys[keys.length - 1][column];
	}

	private static float smooth(float t) {
		t = Math.max(0, Math.min(1, t));
		return t * t * (3 - 2 * t);
	}
}
