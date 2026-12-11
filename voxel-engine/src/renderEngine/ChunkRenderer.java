package renderEngine;

import java.util.List;
import java.util.Map;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector3f;

import entities.Entity;
import models.RawModel;
import models.TexturedModel;
import shaders.ChunkShader;
import shaders.StaticShader;
import textures.ModelTexture;
import toolbox.Maths;
import world.chunk.Chunk;

public class ChunkRenderer {

	private ChunkShader shader;

	public ChunkRenderer(ChunkShader shader, Matrix4f projectionMatrix) {
		this.shader = shader;
		shader.start();
		shader.loadProjectionMatrix(projectionMatrix);
		shader.stop();

	}

	public void render(List<Chunk> chunks) {
		GL13.glActiveTexture(GL13.GL_TEXTURE0);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, world.ModelLoader.groundTexture);

		for (Chunk chunk : chunks) {

			prepareModel(chunk.getChunkModel());
			
			prepareInstance(new Vector3f(chunk.getPosition().x, 0, chunk.getPosition().y));
			GL11.glDrawElements(GL11.GL_TRIANGLES, chunk.getChunkModel().getVertexCount(), GL11.GL_UNSIGNED_INT, 0);
			
		}
		unbindTexturedModel();
	}

	private void prepareModel(RawModel model) {

		GL30.glBindVertexArray(model.getVaoID());
		GL20.glEnableVertexAttribArray(0);
		GL20.glEnableVertexAttribArray(1);
		GL20.glEnableVertexAttribArray(2);
	}

	private void unbindTexturedModel() {
		GL20.glDisableVertexAttribArray(0);
		GL20.glDisableVertexAttribArray(1);
		GL20.glDisableVertexAttribArray(2);
		GL30.glBindVertexArray(0);
	}

	private void prepareInstance(Vector3f pos) {
		Matrix4f transformationMatrix = Maths.createTransformationMatrix(pos, 0,0,0,1);
		shader.loadTransformationMatrix(transformationMatrix);

	}

}
