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
import shaders.ChunkShader;
import shaders.SkyShader;
import shaders.StaticShader;
import toolbox.Maths;
import world.chunk.Chunk;

public class MasterRenderer {

	private static final float FOV = 55;
	private static final float NEAR_PLANE = 0.1f;
	private static final float FAR_PLANE = 5000;// 35 (25)

	public static float RED = 0.35f;// 0.6
	public static float GREEN = 0.55f;// 0.8
	public static float BLUE = 1f;
	// Light on faces turned away from the sun (sky-tinted).
	public static Vector3f AMBIENT = new Vector3f(0.5f, 0.53f, 0.6f); // 1

	private Matrix4f projectionMatrix;

	private SkyShader skyShader = new SkyShader();
	private StaticShader shader = new StaticShader();
	private ChunkShader chunkShader = new ChunkShader();
	private Renderer renderer;
	private SkyRenderer skyRenderer;
	private ChunkRenderer chunkRenderer;
	private Camera camera;
	private NormalMappingRenderer normalMappingRenderer;

	private Map<TexturedModel, List<Entity>> entities = new HashMap<TexturedModel, List<Entity>>();
	private Map<TexturedModel, List<Entity>> normalMapEntities = new HashMap<TexturedModel, List<Entity>>();
	private List<Chunk> chunks = new ArrayList<Chunk>();

	public MasterRenderer(Camera camera) {
		this.camera = camera;
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glCullFace(GL11.GL_BACK);
		createProjectionMatrix();
		renderer = new Renderer(shader, projectionMatrix);
		skyRenderer = new SkyRenderer(skyShader, projectionMatrix, camera);
		chunkRenderer = new ChunkRenderer(chunkShader, projectionMatrix);
		normalMappingRenderer = new NormalMappingRenderer(projectionMatrix);
	}

	public void render(List<Light> lights, Light sun) {

		Matrix4f viewMatrix = Maths.createViewMatrix(camera);

		prepare();
		shader.start();
		shader.loadSkyColour(RED, GREEN, BLUE);
		shader.loadLights(lights);
		shader.loadViewMatrix(viewMatrix);
		renderer.render(entities);
		shader.stop();

		skyShader.start();
		skyRenderer.updateViewMatrix(viewMatrix);
		skyRenderer.render(sun.getPosition());
		skyShader.stop();

		normalMappingRenderer.render(normalMapEntities, lights, camera);
		
		chunkShader.start();
		chunkShader.loadSkyColour(RED, GREEN, BLUE);
		chunkShader.loadLights(lights);
		chunkShader.loadViewMatrix(viewMatrix);
		chunkRenderer.render(chunks);

		chunkShader.stop();

		chunks.clear();
		entities.clear();
		normalMapEntities.clear();
		
	}

	public void processEntity(Entity entity) {

		TexturedModel entityModel = entity.getModel();
		List<Entity> batch = entities.get(entityModel);
		if (batch != null) {
			batch.add(entity);

		} else {
			List<Entity> newBatch = new ArrayList<Entity>();
			newBatch.add(entity);
			entities.put(entityModel, newBatch);
		}
	}
	
	public void processNormalMapEntity(Entity entity) {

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
	

	public void processChunk(Chunk chunk) {
		chunks.add(chunk);
	}

	public void cleanUp() {
		shader.cleanUp();
		normalMappingRenderer.cleanUp();
		skyShader.cleanUp();
	}

	public void prepare() {
		GL11.glEnable(GL11.GL_DEPTH_TEST);

		GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
		GL11.glClearColor(RED, GREEN, BLUE, 1);
	}

	private void createProjectionMatrix() {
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

	public Matrix4f getProjectionMatrix() {
		return projectionMatrix;

	}

}
