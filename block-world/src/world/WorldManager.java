package world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;

import org.lwjgl.opengl.Display;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector3f;
import org.lwjgl.util.vector.Vector4f;

import entities.Camera;
import entities.Entity;
import entities.Light;
import renderEngine.MasterRenderer;
import toolbox.Maths;

public class WorldManager {

	private HashMap<Integer, Chunk> chunks = new HashMap<Integer, Chunk>();
	private HashMap<Integer, Vector3f> IDs = new HashMap<Integer, Vector3f>();
	private List<Light> lights = new ArrayList<Light>();
	// Solid block cells of all loaded chunks, for collision queries.
	private HashSet<Long> solidBlocks = new HashSet<Long>();

	private WorldCreator creator = new WorldCreator();
	private RandomGenerator generator = new RandomGenerator();
	private MasterRenderer renderer = new MasterRenderer();

	private final int RADIUS = 90;

	private static final float FOV = 70;
	private static final float NEAR_PLANE = 0.1f;
	private static final float FAR_PLANE = 100;// 35 (25)

	private Matrix4f projectionMatrix;

	public WorldManager(Camera camera) {

		this.lights = creator.createLights(lights);

		int height = generator.getHeight(500, 500);
		camera.setPosition(new Vector3f(500.5f, height + 10, 500.5f));
		ModelLoader.setAttributes();
		createProjectionMatrix();

		updateWorld(camera);
	}

	private void createProjectionMatrix() {

		float aspectRatio = (float) Display.getWidth() / (float) Display.getHeight();
		float y_scale = (float) ((1f / Math.tan(Math.toRadians(FOV / 2f))) * aspectRatio);
		float x_scale = y_scale / aspectRatio;
		float frustum_lenght = FAR_PLANE - NEAR_PLANE;

		projectionMatrix = new Matrix4f();
		projectionMatrix.m00 = x_scale;
		projectionMatrix.m11 = y_scale;
		projectionMatrix.m22 = -((FAR_PLANE + NEAR_PLANE) / frustum_lenght);
		projectionMatrix.m23 = -1;
		projectionMatrix.m32 = -((2 * NEAR_PLANE * FAR_PLANE) / frustum_lenght);
		projectionMatrix.m33 = 0;

	}

	public void updateWorld(Camera camera) {

		updateCurrentSurrounding(camera);

		Matrix4f allMatrix = new Matrix4f();
		Matrix4f.mul(projectionMatrix, Maths.createViewMatrix(camera), allMatrix);

		int count = 0;
		int count2 = 0;
		for (int i : chunks.keySet()) {
			Vector3f pos = chunks.get(i).getPosition();

			Vector4f pos4f = new Vector4f(pos.x, pos.y, pos.z, 1);

			Vector4f displayVec = new Vector4f();

			Matrix4f.transform(allMatrix, pos4f, displayVec);

			if (displayVec.x < 70 && displayVec.x > -70 && displayVec.y < 70 && displayVec.y > -70 && displayVec.z > 0) {
				
				
				for (Entity entity : chunks.get(i).getEntities()) {

					renderer.processEntity(entity);
					count++;

				}

			} else {
				for (Entity entity : chunks.get(i).getEntities()) {

					count2++;
				}
			}

		}

		renderer.render(lights, camera);
	}

	public void updateCurrentSurrounding(Camera camera) {

		IDs.clear();

		Vector3f position = new Vector3f();

		position.x = Maths.getRoundedComponent((int) camera.getPosition().x);
		position.y = Maths.getRoundedComponent((int) camera.getPosition().y);
		position.z = Maths.getRoundedComponent((int) camera.getPosition().z);

		for (int x = (int) (-RADIUS + position.x + 10); x < RADIUS + position.x; x += 10) {

			for (int z = Maths
					.getRoundedComponent((int) (10 - Math.sqrt(Math.pow(RADIUS, 2) - Math.pow(x - position.x, 2)) + position.z)); z < (int) Math.sqrt(Math.pow(RADIUS, 2) - Math.pow(x - position.x, 2))
							+ position.z; z += 10) {

				for (int y = Maths.getRoundedComponent(
						(int) (10 - (int) Math.sqrt(Math.pow(RADIUS, 2) - Math.pow(Math.sqrt(Math.pow(x - position.x, 2) + Math.pow(z - position.z, 2)), 2)) + position.y)); y < (int) Math
								.sqrt(Math.pow(RADIUS, 2) - Math.pow(Math.sqrt(Math.pow(x - position.x, 2) + Math.pow(z - position.z, 2)), 2)) + position.y; y += 10) {

					IDs.put(Maths.getChunkID(x, y, z), new Vector3f(x, y, z));

				}
			}
		}

		Iterator<Integer> iterator = chunks.keySet().iterator();

		boolean changed = !IDs.isEmpty();
		while (iterator.hasNext()) {
			int i = iterator.next();

			if (IDs.containsKey(i)) {
				IDs.remove(i);

			} else {
				iterator.remove();
				changed = true;
			}
		}

		if (!IDs.isEmpty()) {
			for (int i : IDs.keySet()) {

				chunks.put(i, new Chunk(IDs.get(i)));

			}
		}

		if (changed) {
			// Chunks only change when the player crosses a chunk border.
			solidBlocks.clear();
			for (Chunk chunk : chunks.values()) {
				for (Entity entity : chunk.getEntities()) {
					Vector3f p = entity.getPosition();
					solidBlocks.add(blockKey(Math.round(p.x), Math.round(p.y), Math.round(p.z)));
				}
			}
		}

	}

	public boolean isSolid(int x, int y, int z) {
		return solidBlocks.contains(blockKey(x, y, z));
	}

	private static long blockKey(int x, int y, int z) {
		return ((long) x & 0x1FFFFF) | (((long) y & 0x1FFFFF) << 21) | (((long) z & 0x1FFFFF) << 42);
	}

	public List<Light> getLights() {
		return this.lights;
	}

	public void cleanUp() {

		renderer.cleanUp();
	}

}
