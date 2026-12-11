package world;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.util.vector.Vector3f;

import entities.Entity;

public class Chunk {

	private Vector3f position;
	private final int SIZE = 10;
	private List<Entity> entities = new ArrayList<Entity>();
	private RandomGenerator generator = new RandomGenerator();

	public Chunk(Vector3f position) {
		this.position = position;
		createEntities();

	}

	public Vector3f getPosition() {
		return position;
	}

	private void createEntities() {

		for (int x = (int) position.x; x < (int) position.x + SIZE; x++) {
			for (int z = (int) position.z; z < (int) position.z + SIZE; z++) {

				int height = generator.getHeight(x, z);

				if (position.y < height) {

					entities.add(new Entity(ModelLoader.grassCube, new Vector3f(x, generator.getHeight(x, z), z)));

					int a = generator.getHeight(x - 1, z) - height;
					int b = generator.getHeight(x, z - 1) - height;
					int c = generator.getHeight(x, z + 1) - height;
					int d = generator.getHeight(x + 1, z) - height;

					int difference = Math.min(Math.min(a, b), Math.min(c, d));

					if (difference < -1) {
						for (int i = difference; i < 0; i++) {
							entities.add(new Entity(ModelLoader.earthCube, new Vector3f(x, generator.getHeight(x, z) + i, z)));
						}
					}

				}

			}
		}
	}

	public List<Entity> getEntities() {
		return entities;
	}

}
