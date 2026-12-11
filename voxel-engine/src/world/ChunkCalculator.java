package world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import org.lwjgl.Sys;
import org.lwjgl.input.Keyboard;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector2f;
import org.lwjgl.util.vector.Vector3f;
import org.lwjgl.util.vector.Vector4f;

import entities.Camera;
import entities.Entity;
import models.RawModel;
import models.TexturedModel;
import renderEngine.Loader;
import renderEngine.MasterRenderer;
import toolbox.Maths;
import world.chunk.Chunk;

public class ChunkCalculator {

	List<Entity> entities = new ArrayList<Entity>();

	private HashMap<Integer, Chunk> chunks = new HashMap<Integer, Chunk>();
	private HashMap<Integer, Chunk> loadedChunks = new HashMap<Integer, Chunk>();
	private HashMap<Integer, Chunk> nearChunks = new HashMap<Integer, Chunk>();

	private HashMap<Integer, Vector2f> IDs = new HashMap<Integer, Vector2f>();
	private List<Integer> processedChunks = new ArrayList<Integer>();

	private final int RADIUS = 400;

	private Camera camera;
	private MasterRenderer renderer;

	private Matrix4f projectionMatrix;
	private Matrix4f projectionViewMatrix;
	private RandomGenerator generator;
	private StructureGenerator structureGenerator = DemoScene.enabled ? new StructureGenerator(DemoScene.SEED) : new StructureGenerator();
	private int count = 0;

	public ChunkCalculator(Camera camera, MasterRenderer renderer, RandomGenerator generator) {
		this.renderer = renderer;
		this.generator = generator;
		projectionMatrix = renderer.getProjectionMatrix();
		this.camera = camera;
	}

	public void update() {
		count = 0;
		processedChunks.clear();
		nearChunks.clear();
		projectionViewMatrix = Matrix4f.mul(projectionMatrix, Maths.createViewMatrix(camera), null);

		updateCurrentSurrounding();

		for (int i : chunks.keySet()) {

			if (chunks.get(i).getChunkModel() != null) {
				if (120 > Maths.getDistance(chunks.get(i).getMiddle(), camera.getPosition())) {

					nearChunks.put(Maths.getChunkID(chunks.get(i).getPosition().x, chunks.get(i).getPosition().y), chunks.get(i));

					renderer.processChunk(chunks.get(i));

					for (Entity entity : chunks.get(i).getEntities()) {
						renderer.processNormalMapEntity(entity);
						count++;
					}

				} else {

					for (Vector3f position : chunks.get(i).getCorners()) {
						Vector4f displayPos = transformPosition(position);
						if (checkPosition(i, displayPos)) {

							break;
						}
					}
				}
			}

		}
	}

	private Vector4f transformPosition(Vector3f pos) {

		Vector4f pos4f = new Vector4f(pos.x, pos.y, pos.z, 1);

		Vector4f displayVec = Matrix4f.transform(projectionViewMatrix, pos4f, null);

		displayVec.x = displayVec.x / displayVec.w;
		displayVec.y = displayVec.y / displayVec.w;

		return displayVec;
	}

	// Culling: draw a far chunk only if a corner of its bounding box is on screen
	private boolean checkPosition(int chunkID, Vector4f position) {
		if (position.x < 1 && position.x > -1 && position.y < 1 && position.y > -1 && position.z > -1) {
			renderer.processChunk(chunks.get(chunkID));

			for (Entity entity : chunks.get(chunkID).getEntities()) {
				renderer.processNormalMapEntity(entity);
				count++;
			}
			return true;
		}
		return false;

	}

	private void testChunkLoadTime() {
		long start = System.currentTimeMillis();
		for (int i = 0; i < 10; i++) {
			Chunk chunk = new Chunk(new Vector2f(i, i), generator, structureGenerator);
		}
		System.out.println("loadtime: " + (System.currentTimeMillis() - start));
	}

	// Activates the chunks within RADIUS of the camera (generating new ones) and deactivates the rest
	private void updateCurrentSurrounding() {

		IDs.clear();

		Vector3f position = new Vector3f();

		position.x = Maths.getRoundedComponent((int) camera.getPosition().x);
		position.y = Maths.getRoundedComponent((int) camera.getPosition().y);
		position.z = Maths.getRoundedComponent((int) camera.getPosition().z);

		for (int x = Maths.getRoundedComponent((int) (100 - RADIUS + position.x)); x < RADIUS + position.x; x += 100) {

			for (int z = Maths.getRoundedComponent((int) (100 - Math.sqrt(Math.pow(RADIUS, 2) - Math.pow(x - position.x, 2)) + position.z)); z < (int) Math.sqrt(Math.pow(RADIUS, 2) - Math.pow(x - position.x, 2))
					+ position.z; z += 100) {

				IDs.put(Maths.getChunkID(x, z), new Vector2f(x, z));

			}
		}

		Iterator<Integer> iterator = chunks.keySet().iterator();

		while (iterator.hasNext()) {
			int i = iterator.next();

			if (IDs.containsKey(i)) {
				IDs.remove(i);

			} else {
				iterator.remove();

			}
		}

		if (!IDs.isEmpty()) {
			for (int i : IDs.keySet()) {

				if (loadedChunks.containsKey(i)) {
					chunks.put(i, loadedChunks.get(i));
				} else {
					Chunk chunk = new Chunk(IDs.get(i), generator, structureGenerator);
					chunks.put(i, chunk);
					loadedChunks.put(i, chunk);
				}

			}
		}

	}

	public HashMap<Integer, Chunk> getNearChunks() {
		return nearChunks;
	}

}
