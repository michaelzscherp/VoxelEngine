package world.chunk;

import org.lwjgl.util.vector.Vector2f;
import org.lwjgl.util.vector.Vector3f;

import models.RawModel;
import postProcessingEffects.mouseCircle.MouseCircle;
import renderEngine.Loader;
import world.ModelLoader;
import world.RandomGenerator;

public class Chunk {

	private Vector3f position = new Vector3f(-500, 0, -500);
	private final int SIZE = 1000;

	private RawModel chunkModel;

	private final int VERTEX_COUNT = 100;
	// The ground texture repeats this many times across the chunk (it tiles seamlessly).
	private static final float TEXTURE_TILES = 10;

	private float FIELDSIZE = (float) SIZE / VERTEX_COUNT;

	private final int count = VERTEX_COUNT * VERTEX_COUNT;

	private float[] vertices = new float[count * 3];
	private float[] normals = new float[count * 3];
	private float[] tangents = new float[count * 3];
	private float[] textureCoords = new float[count * 2];
	private int[] indices = new int[6 * (VERTEX_COUNT - 1) * (VERTEX_COUNT - 1)];

	public Chunk(int size) {

		generateNewFlatTerrain();

	}

	/**
	 * Raises (amount > 0) or lowers the terrain around a point. The brush is a Gaussian with a
	 * fixed peak: the center moves by `amount`, and the falloff scales with the brush radius
	 * (sigma = radius / 2, so the circle marks about two sigma).
	 */
	public void updateCurrentTerrain(Vector3f center, float amount) {
		float sigma = MouseCircle.radius / 2;
		float reach = 3 * sigma;

		for (int i = 0; i < count; i++) {
			float dx = vertices[i * 3] + position.x - center.x;
			float dz = vertices[i * 3 + 2] + position.z - center.z;
			float distanceSquared = dx * dx + dz * dz;
			if (distanceSquared < reach * reach) {
				vertices[i * 3 + 1] += amount * (float) Math.exp(-0.5 * distanceSquared / (sigma * sigma));
			}
		}

		for (int i = 0; i < count; i++) {
			Vector3f normal = generateNormal(i);
			normals[i * 3] = normal.x;
			normals[i * 3 + 1] = normal.y;
			normals[i * 3 + 2] = normal.z;

			Vector3f tangent = generateTangent(i);
			tangents[i * 3] = tangent.x;
			tangents[i * 3 + 1] = tangent.y;
			tangents[i * 3 + 2] = tangent.z;
		}

		// Overwrite the existing buffers instead of creating a new VAO for every stroke.
		int[] buffers = chunkModel.getBuffers();
		Loader.updateBuffer(buffers[0], vertices);
		Loader.updateBuffer(buffers[2], normals);
		Loader.updateBuffer(buffers[3], tangents);
	}

	private void generateNewFlatTerrain() {

		int vertexPointer = 0;
		for (int z = 0; z < VERTEX_COUNT; z++) {
			for (int x = 0; x < VERTEX_COUNT; x++) {

				float xPos = (float) x / ((float) VERTEX_COUNT - 1) * SIZE;
				float zPos = (float) z / ((float) VERTEX_COUNT - 1) * SIZE;

				vertices[vertexPointer * 3] = xPos;
				vertices[vertexPointer * 3 + 1] = 0;
				vertices[vertexPointer * 3 + 2] = zPos;

				normals[vertexPointer * 3] = 0;
				normals[vertexPointer * 3 + 1] = 1;
				normals[vertexPointer * 3 + 2] = 0;

				tangents[vertexPointer * 3] = 1;
				tangents[vertexPointer * 3 + 1] = 0;
				tangents[vertexPointer * 3 + 2] = 0;

				textureCoords[vertexPointer * 2] = (float) x / ((float) VERTEX_COUNT - 1) * TEXTURE_TILES;
				textureCoords[vertexPointer * 2 + 1] = (float) z / ((float) VERTEX_COUNT - 1) * TEXTURE_TILES;
				vertexPointer++;
			}
		}
		int pointer = 0;
		for (int gz = 0; gz < VERTEX_COUNT - 1; gz++) {
			for (int gx = 0; gx < VERTEX_COUNT - 1; gx++) {
				int topLeft = (gz * VERTEX_COUNT) + gx;
				int topRight = topLeft + 1;
				int bottomLeft = ((gz + 1) * VERTEX_COUNT) + gx;
				int bottomRight = bottomLeft + 1;
				indices[pointer++] = topLeft;
				indices[pointer++] = bottomLeft;
				indices[pointer++] = topRight;
				indices[pointer++] = topRight;
				indices[pointer++] = bottomLeft;
				indices[pointer++] = bottomRight;
			}
		}

		this.chunkModel = Loader.loadDynamicToVAO(vertices, textureCoords, normals, tangents, indices);
	}

	private Vector3f generateNormal(int vertexPointer) {

		float hL = getHeight((vertexPointer - 1) * 3 + 1, vertexPointer);
		float hR = getHeight((vertexPointer + 1) * 3 + 1, vertexPointer);
		float hD = getHeight((vertexPointer + VERTEX_COUNT) * 3 + 1, vertexPointer);
		float hU = getHeight((vertexPointer - VERTEX_COUNT) * 3 + 1, vertexPointer);

		// hD is the next row (z + 1), hU the previous one (z - 1).
		Vector3f normal = new Vector3f(hL - hR, 2 * FIELDSIZE, hU - hD);
		normal.normalise();
		return normal;
	}

	private float getHeight(int pointer, int pointer2) {
		if (pointer < 0 || pointer > VERTEX_COUNT * VERTEX_COUNT * 3) {

			return vertices[pointer2 * 3 + 1];
		} else {

			return vertices[pointer];
		}

	}

	////////
	private Vector3f generateTangent(int vertexPointer) {

		float hL = getHeight((vertexPointer - 1) * 3 + 1, vertexPointer);
		float hR = getHeight((vertexPointer + 1) * 3 + 1, vertexPointer);
		// Tangent along +x, following the slope.
		Vector3f tangent = new Vector3f(2 * FIELDSIZE, hR - hL, 0);
		tangent.normalise();
		return tangent;
	}

	/** Terrain height at a world position: the nearest vertex, or 0 outside the chunk. */
	public float getHeightAt(float worldX, float worldZ) {
		int x = Math.round((worldX - position.x) / SIZE * (VERTEX_COUNT - 1));
		int z = Math.round((worldZ - position.z) / SIZE * (VERTEX_COUNT - 1));
		if (x < 0 || z < 0 || x >= VERTEX_COUNT || z >= VERTEX_COUNT) {
			return 0;
		}
		return vertices[(z * VERTEX_COUNT + x) * 3 + 1];
	}

	public RawModel getChunkModel() {
		return chunkModel;

	}

	public int getSize() {
		return SIZE;
	}

	public Vector3f getPosition() {
		return position;
	}

}
