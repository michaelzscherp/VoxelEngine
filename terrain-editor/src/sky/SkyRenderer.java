package sky;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector3f;

import entities.Camera;
import entities.Entity;
import models.RawModel;
import models.TexturedModel;
import toolbox.Maths;
import world.ModelLoader;

public class SkyRenderer {

	private SkyShader shader;
	private Camera camera;
	private Entity entity;

	public SkyRenderer(SkyShader shader, Matrix4f projectionMatrix, Camera camera, Vector3f skyColour) {
		this.camera = camera;
		this.shader = shader;
		shader.start();
		shader.loadProjectionMatrix(projectionMatrix);
		shader.loadSkyColour(skyColour);

		shader.stop();

		entity = new Entity(ModelLoader.sky, null, 0, 0, 0, 2000);

	}

	private Matrix4f viewMatrix;

	public void render() {

		entity.setPosition(new Vector3f(camera.getPosition().x + 2000, camera.getPosition().y + 2000, camera.getPosition().z + 2000));

		prepareTexturedModel(entity.getModel());
		prepareInstance(entity);
		GL11.glDrawElements(GL11.GL_TRIANGLES, entity.getModel().getRawModel().getVertexCount(), GL11.GL_UNSIGNED_INT, 0);

		unbindTexturedModel();

	}

	private void prepareTexturedModel(TexturedModel model) {
		RawModel rawModel = model.getRawModel();
		GL30.glBindVertexArray(rawModel.getVaoID());
		GL20.glEnableVertexAttribArray(0);
		GL20.glEnableVertexAttribArray(1);
		GL20.glEnableVertexAttribArray(2);
		GL13.glActiveTexture(GL13.GL_TEXTURE0);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, model.getTexture().getID());

		GL11.glTexParameterf(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
		GL11.glTexParameterf(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_CLAMP);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_CLAMP);
	}

	private void unbindTexturedModel() {
		GL20.glDisableVertexAttribArray(0);
		GL20.glDisableVertexAttribArray(1);
		GL20.glDisableVertexAttribArray(2);
		GL30.glBindVertexArray(0);
	}

	public void updateViewMatrix(Matrix4f viewMatrix) {
		this.viewMatrix = viewMatrix;
	}

	private void prepareInstance(Entity entity) {
		Matrix4f transformationMatrix = Maths.createTransformationMatrix(entity.getPosition(), entity.getRotX(), entity.getRotY(), entity.getRotZ(), entity.getScale());
		transformationMatrix.m00 = viewMatrix.m00;
		transformationMatrix.m01 = viewMatrix.m10;
		transformationMatrix.m02 = viewMatrix.m20;
		transformationMatrix.m10 = viewMatrix.m01;
		transformationMatrix.m11 = viewMatrix.m11;
		transformationMatrix.m12 = viewMatrix.m21;
		transformationMatrix.m20 = viewMatrix.m02;
		transformationMatrix.m21 = viewMatrix.m12;
		transformationMatrix.m22 = viewMatrix.m22;

		Matrix4f transformationViewMatrix = Matrix4f.mul(viewMatrix, transformationMatrix, null);
		float scale = 1000;
		Matrix4f.scale(new Vector3f(scale, scale, scale), transformationViewMatrix, transformationViewMatrix);

		shader.loadTransformationViewMatrix(transformationViewMatrix);

	}

}
