package world.chunk;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

import org.lwjgl.util.vector.Vector2f;
import org.lwjgl.util.vector.Vector3f;

import entities.Entity;
import models.RawModel;
import renderEngine.Loader;
import textures.ModelTexture;
import toolbox.Maths;
import world.ModelLoader;
import world.RandomGenerator;
import world.StructureGenerator;

public class Chunk {

	private Vector2f position;
	private final int SIZE = 100;
	private float distance = 3f;
	private float offset = 10f;
	private RandomGenerator generator;
	private StructureGenerator structureGenerator;
	private RawModel chunkModel;

	private Vector3f[] corners = new Vector3f[8];
	private int[] neighbourIDs = new int[6];
	private List<Entity> entities = new ArrayList<Entity>();
	private Random random = new Random();

	private float minHeight;
	private float maxHeight;

	private float minBoxHeight = 3;
	private float maxBoxHeight = 16;

	private final int VERTEX_COUNT = 6;

	private float FIELDSIZE = SIZE / VERTEX_COUNT;

	public Chunk(Vector2f position, RandomGenerator generator, StructureGenerator structureGenerator) {
		this.position = position;
		this.generator = generator;

		minHeight = generator.getHeight(position.x + SIZE / 2, position.y + SIZE / 2) - offset;
		maxHeight = minHeight + maxBoxHeight + 2 * offset;
		this.structureGenerator = structureGenerator;

		corners[0] = new Vector3f(position.x, minHeight, position.y);
		corners[1] = new Vector3f(position.x + SIZE, maxHeight, position.y + SIZE);
		corners[2] = new Vector3f(position.x, minHeight, position.y + SIZE);
		corners[3] = new Vector3f(position.x + SIZE, maxHeight, position.y);
		corners[4] = new Vector3f(position.x + SIZE, minHeight, position.y + SIZE);
		corners[5] = new Vector3f(position.x + SIZE, minHeight, position.y);
		corners[6] = new Vector3f(position.x, maxHeight, position.y);
		corners[7] = new Vector3f(position.x, maxHeight, position.y + SIZE);

		chunkModel = generateChunkModel();

		float xOffset = 0;
		float zOffset = 0;

		// The demo stages its own occluders instead of the random cube field.
		if (world.DemoScene.enabled) {
			return;
		}
		for (float x = position.x; x < position.x + SIZE; x += distance) {
			for (float z = position.y; z < position.y + SIZE; z += distance) {
				if (random.nextInt(3) == 1) {
					for (float y = generator.getHeight(x, z); y < generator.getHeight(x, z)
							+ random.nextFloat() * maxBoxHeight - minBoxHeight + minBoxHeight; y += 3f) {
						xOffset += random.nextFloat() * 0.6f - 0.3f;
						zOffset += random.nextFloat() * 0.6f - 0.3f;
						entities.add(new Entity(ModelLoader.cube, new Vector3f(x + xOffset, y, z + zOffset),
								random.nextFloat() * 6 - 3, random.nextFloat() * 6 - 3, random.nextFloat() * 6 - 3,
								3f));
					}

				}

			}
		}

	}

	private RawModel generateChunkModel() {
		int count = VERTEX_COUNT * VERTEX_COUNT;
		float[] vertices = new float[count * 3];
		float[] normals = new float[count * 3];
		float[] randoms = new float[count];
		int[] indices = new int[6 * (VERTEX_COUNT - 1) * (VERTEX_COUNT - 1)];
		int vertexPointer = 0;

		Random random = new Random();
		for (int z = 0; z < VERTEX_COUNT; z++) {
			for (int x = 0; x < VERTEX_COUNT; x++) {
				float xPos = (float) x / ((float) VERTEX_COUNT - 1) * SIZE;
				float zPos = (float) z / ((float) VERTEX_COUNT - 1) * SIZE;

				vertices[vertexPointer * 3] = xPos;
				vertices[vertexPointer * 3 + 1] = generator.getHeight(xPos + position.x, zPos + position.y);
				vertices[vertexPointer * 3 + 2] = zPos;

				Vector3f normal = generateNormal(xPos + position.x, zPos + position.y);

				normals[vertexPointer * 3] = normal.x;
				normals[vertexPointer * 3 + 1] = normal.y;
				normals[vertexPointer * 3 + 2] = normal.z;

				randoms[vertexPointer] = structureGenerator.getStructureValue(xPos + position.x, zPos + position.y);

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
		return ModelLoader.loader.loadChunkToVAO(vertices, randoms, normals, indices);
	}

	private Vector3f generateNormal(float x, float z) {

		float hL = generator.getHeight(x - FIELDSIZE, z);
		float hR = generator.getHeight(x + FIELDSIZE, z);
		float hD = generator.getHeight(x, z - FIELDSIZE);
		float hU = generator.getHeight(x, z + FIELDSIZE);

		Vector3f normal = new Vector3f(hL - hR, 2 * FIELDSIZE, hD - hU);
		normal.normalise();
		return normal;
	}

	public RawModel getChunkModel() {
		return chunkModel;

	}

	public int[] getNeighbourIDs() {
		return neighbourIDs;
	}

	public int getSize() {
		return SIZE;
	}

	public Vector3f[] getCorners() {
		return corners;
	}

	public Vector2f getPosition() {
		return position;
	}

	public List<Entity> getEntities() {
		return entities;
	}

	public Vector3f getMiddle() {
		return new Vector3f(position.x + (SIZE / 2), minHeight + ((maxHeight - minHeight) / 2),
				position.y + (SIZE / 2));
	}

}
