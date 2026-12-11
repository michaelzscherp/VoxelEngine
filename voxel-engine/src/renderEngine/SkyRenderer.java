package renderEngine;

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
import shaders.SkyShader;
import toolbox.Maths;
import world.ModelLoader;

public class SkyRenderer {

	private SkyShader shader;
	private Camera camera;
	private Entity entity ;

	public SkyRenderer(SkyShader shader, Matrix4f projectionMatrix, Camera camera) {
		this.camera = camera;
		this.shader = shader;
		shader.start();
		shader.loadProjectionMatrix(projectionMatrix);
		shader.stop();

		entity = new Entity(ModelLoader.sky, null, 0, 0, 0, 2000);

	}

	private Matrix4f viewMatrix;

	// Distance of the sun disc from the camera (inside the far plane of 5000).
	private static final float SUN_DISTANCE = 3464;

	public void render(Vector3f sunPosition) {

		// Same direction as the light, so the disc projects to exactly the same screen point
		// as the god-ray center (WorldManager.sunPositionScreenSpace()).
		Vector3f direction = Vector3f.sub(sunPosition, camera.getPosition(), null);
		direction.normalise();
		direction.scale(SUN_DISTANCE);
		entity.setPosition(Vector3f.add(camera.getPosition(), direction, null));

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
		// Billboard size of the sun disc. The demo uses a smaller disc and lets the
		// god-ray glow carry the brightness.
		float scale = world.DemoScene.enabled ? 200 : 500;
		Matrix4f.scale(new Vector3f(scale, scale, scale), transformationViewMatrix, transformationViewMatrix);

		shader.loadTransformationViewMatrix(transformationViewMatrix);

	}

}
