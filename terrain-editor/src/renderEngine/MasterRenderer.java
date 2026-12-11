package renderEngine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector3f;

import entities.Camera;
import entities.Entity;
import entities.Light;
import models.TexturedModel;
import normalMappingRenderer.NormalMappingRenderer;
import sky.SkyRenderer;
import sky.SkyShader;
import toolbox.Maths;
import world.chunk.Chunk;

public class MasterRenderer {

	private static final float FOV = 55;
	private static final float NEAR_PLANE = 0.1f;
	private static final float FAR_PLANE = 5000;// 35 (25)

	public static final float RED = 0.47f;
	public static final float GREEN = 0.62f;
	public static final float BLUE = 0.82f;

	private static Matrix4f projectionMatrix;

	private static SkyShader skyShader = new SkyShader();
	private static SkyRenderer skyRenderer;
	private static Camera camera;
	private static NormalMappingRenderer normalMappingRenderer;
	private static Matrix4f viewMatrix;

	private static Map<TexturedModel, List<Entity>> normalMapEntities = new HashMap<TexturedModel, List<Entity>>();

	public static void init(Camera camera) {
		MasterRenderer.camera = camera;
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glCullFace(GL11.GL_BACK);
		createProjectionMatrix();
		skyRenderer = new SkyRenderer(skyShader, projectionMatrix, camera, new Vector3f(RED, GREEN, BLUE));
		normalMappingRenderer = new NormalMappingRenderer(projectionMatrix);
	}

	public static void render(List<Light> lights) {

		viewMatrix = Maths.createViewMatrix(camera);

		prepare();
		skyShader.start();
		skyRenderer.updateViewMatrix(viewMatrix);
		skyRenderer.render();
		skyShader.stop();

		normalMappingRenderer.render(normalMapEntities, lights, camera);

		normalMapEntities.clear();

	}

	public static void processNormalMapEntity(Entity entity) {

		TexturedModel entityModel = entity.getModel();
		List<Entity> batch = normalMapEntities.get(entityModel);
		if (batch != null) {
			batch.add(entity);

		} else {
			List<Entity> newBatch = new ArrayList<Entity>();
			newBatch.add(entity);
			normalMapEntities.put(entityModel, newBatch);
		}
	}

	public static void cleanUp() {
		normalMappingRenderer.cleanUp();
		skyShader.cleanUp();
	}

	private static void prepare() {
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
		GL11.glClearColor(RED, GREEN, BLUE, 1);
	}

	private static void createProjectionMatrix() {
		projectionMatrix = new Matrix4f();
		float aspectRatio = (float) Display.getWidth() / (float) Display.getHeight();
		float y_scale = (float) ((1f / Math.tan(Math.toRadians(FOV / 2f))));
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

	public static Matrix4f getProjectionMatrix() {
		return projectionMatrix;

	}

	public static Matrix4f getViewMatrix() {
		return viewMatrix;

	}

}
