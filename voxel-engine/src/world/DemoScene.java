package world;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.lwjgl.util.vector.Vector3f;

import entities.Entity;

/**
 * Staged scene for showing the god rays (start with --demo): a fixed world seed,
 * a low evening sun, slim pillars and floating blocks between camera and sun, and
 * a scripted camera pan so the sun slides behind the occluders.
 */
public class DemoScene {

	public static boolean enabled = false;
	public static final int SEED = 1234;
	public static final float DURATION = 8; // seconds of camera pan

	// Viewing direction (yaw) in which the sun stands, and its elevation.
	private static final float SUN_YAW = 145;
	private static final float SUN_ELEVATION = 11;
	public static final Vector3f SUN_COLOUR = new Vector3f(1.0f, 0.78f, 0.55f);
	public static final float[] SKY_COLOUR = { 0.22f, 0.25f, 0.38f };

	private final List<Entity> entities = new ArrayList<Entity>();

	public static Vector3f sunOffset() {
		double yaw = Math.toRadians(SUN_YAW), elevation = Math.toRadians(SUN_ELEVATION);
		float distance = 25000;
		return new Vector3f((float) (Math.sin(yaw) * Math.cos(elevation) * distance), (float) (Math.sin(elevation) * distance),
				(float) (-Math.cos(yaw) * Math.cos(elevation) * distance));
	}

	private static float eased(float seconds) {
		float t = Math.max(0, Math.min(1, seconds / DURATION));
		return t * t * (3 - 2 * t);
	}

	/** Camera yaw at time t: a slow, eased pan across the sun. */
	public static float yaw(float seconds) {
		return SUN_YAW - 12 + 24 * eased(seconds);
	}

	/**
	 * Player position at time t: a sideways walk across the line of sight to the sun.
	 * The pillar rows are at different distances, so they slide past each other
	 * (parallax) and the gaps the light shines through open and close.
	 */
	public static Vector3f walk(Vector3f origin, float seconds) {
		double yaw = Math.toRadians(SUN_YAW);
		float sx = (float) Math.cos(yaw), sz = (float) Math.sin(yaw);
		float across = -14 + 28 * eased(seconds);
		return new Vector3f(origin.x + sx * across, origin.y, origin.z + sz * across);
	}

	public static float pitch(float seconds) {
		return -9;
	}

	public DemoScene(RandomGenerator terrain, Vector3f origin) {
		Random random = new Random(SEED);
		double yaw = Math.toRadians(SUN_YAW);
		// Unit vectors towards the sun (on the ground) and across it.
		float fx = (float) Math.sin(yaw), fz = (float) -Math.cos(yaw);
		float sx = -fz, sz = fx;

		// Two rows of slim pillars across the line of sight to the sun.
		addRow(terrain, random, origin, fx, fz, sx, sz, 40, 7f, 1.4f, 5, 22);
		addRow(terrain, random, origin, fx, fz, sx, sz, 80, 12f, 2.4f, 6, 24);

		// Floating, slightly rotated blocks in the sky around the sun.
		for (int i = 0; i < 18; i++) {
			float along = 90 + random.nextFloat() * 120;
			float across = (random.nextFloat() - 0.5f) * 160;
			float x = origin.x + fx * along + sx * across;
			float z = origin.z + fz * along + sz * across;
			float y = terrain.getHeight(x, z) + 22 + random.nextFloat() * 30;
			entities.add(new Entity(ModelLoader.cube, new Vector3f(x, y, z), random.nextFloat() * 40, random.nextFloat() * 40,
					random.nextFloat() * 40, 3 + random.nextFloat() * 4));
		}
	}

	private void addRow(RandomGenerator terrain, Random random, Vector3f origin, float fx, float fz, float sx, float sz,
			float distance, float spacing, float size, int minBlocks, int maxBlocks) {
		for (float position = -80; position <= 80; position += spacing) {
			// Irregular gaps read as ruins rather than a fence.
			float across = position + (random.nextFloat() - 0.5f) * spacing * 0.6f;
			float along = distance + (random.nextFloat() - 0.5f) * 8;
			float x = origin.x + fx * along + sx * across;
			float z = origin.z + fz * along + sz * across;
			float ground = terrain.getHeight(x, z) - size;
			int blocks = minBlocks + random.nextInt(maxBlocks - minBlocks + 1);
			for (int i = 0; i < blocks; i++) {
				entities.add(new Entity(ModelLoader.cube, new Vector3f(x, ground + i * size, z), 0, 0, 0, size));
			}
		}
	}

	public List<Entity> getEntities() {
		return entities;
	}

}
