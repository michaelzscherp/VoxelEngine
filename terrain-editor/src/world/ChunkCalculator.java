package world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.lwjgl.util.vector.Vector3f;

import component.ChunkEditorComponent;
import component.MoveAbleComponent;
import component.RenderComponent;
import component.TargetAbleComponent;
import entities.Entity;
import models.TexturedModel;
import world.chunk.Chunk;

public class ChunkCalculator {

	List<Entity> entities = new ArrayList<Entity>();

	private Chunk chunk;

	private Entity chunkEntity;

	public ChunkCalculator() {

		chunk = new Chunk(500);
		chunkEntity = new Entity(new TexturedModel(chunk.getChunkModel(), ModelLoader.terrainTexture), chunk.getPosition());
		chunkEntity.addComponent(new ChunkEditorComponent(chunk, chunkEntity));
		chunkEntity.addComponent(new RenderComponent(chunkEntity));
		chunkEntity.addComponent(new TargetAbleComponent(true, chunkEntity.getID()));


		// Blocks to select and move, standing on the terrain near one corner.
		// The demo shows only the terrain editor.
		int rows = DemoScript.enabled ? 0 : 8;
		for (int i = 0; i < rows; i++) {
			for (int j = 0; j < 8; j++) {

				Entity entity = new Entity(ModelLoader.cube, new Vector3f(150 + j * 35, 0, 150 + i * 35), 0, 0, 0, 12);
				entity.addComponent(new RenderComponent(entity));
				entity.addComponent(new TargetAbleComponent(true, entity.getID()));
				entity.addComponent(new MoveAbleComponent(entity));

				entities.add(entity);
			}
		}
	}

	public void update() {

		chunkEntity.update();

		for (Entity entity : entities) {
			entity.update();
		}

	}

	public Chunk getChunk() {
		return chunk;
	}

	public HashMap<Integer, Chunk> getNearChunks() {
		return null;
	}

}
