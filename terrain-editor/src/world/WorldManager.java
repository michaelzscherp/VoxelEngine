package world;

import toolbox.Input;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;

import org.lwjgl.Sys;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector2f;
import org.lwjgl.util.vector.Vector3f;
import org.lwjgl.util.vector.Vector4f;

import entities.Camera;
import entities.Entity;
import entities.Light;
import postProcessing.Fbo;
import postProcessing.PostProcessing;
import postProcessingEffects.mouseCircle.MouseCircle;
import renderEngine.Loader;
import renderEngine.MasterRenderer;
import toolbox.Maths;
import toolbox.Timer;
import world.player.OwnPlayer;

public class WorldManager {

	private List<Light> lights = new ArrayList<Light>();

	private ChunkCalculator calculator;
	private Camera camera = new Camera();
	private MasterRenderer renderer;
	private Light sun;

	private OwnPlayer ownPlayer;
	private Fbo multisampleFbo;
	private Fbo colourFbo;
	private Fbo normalFbo;
	private Fbo positionFbo;

	public static Vector4f mousePositionWorldSpace = new Vector4f(1, 1, 1, 1);

	public WorldManager() {
		sun = new Light(new Vector3f(20000, 20000, 20000), new Vector3f(0.9f, 0.9f, 0.9f));

		lights.add(sun);
		ModelLoader.initTextures();
		MasterRenderer.init(camera);
		calculator = new ChunkCalculator();
		// SPAWNPOSITION
		ownPlayer = new OwnPlayer(new Vector3f(0, 100, 0));
		multisampleFbo = new Fbo(Display.getWidth(), Display.getHeight());
		colourFbo = new Fbo(Display.getWidth(), Display.getHeight(), Fbo.DEPTH_TEXTURE);
		normalFbo = new Fbo(Display.getWidth(), Display.getHeight(), Fbo.DEPTH_TEXTURE);
		positionFbo = new Fbo(Display.getWidth(), Display.getHeight(), Fbo.DEPTH_TEXTURE);
		PostProcessing.init();
		updateWorld(0);

	}




	public void updateWorld(int timeSinceLastFrame) {

		sun.setPosition(new Vector3f(camera.getPosition().x + 20000, camera.getPosition().y + 20000, camera.getPosition().z + 20000));

		camera.move(timeSinceLastFrame, ownPlayer);

		// Update the world
		calculator.update();
		ownPlayer.update(timeSinceLastFrame, calculator.getNearChunks(), camera.getYaw());

		// Render
		multisampleFbo.bindFrameBuffer();

		MasterRenderer.render(lights);

		multisampleFbo.unbindFrameBuffer();

		multisampleFbo.resolveToFbo(GL30.GL_COLOR_ATTACHMENT0, colourFbo);

		multisampleFbo.resolveToFbo(GL30.GL_COLOR_ATTACHMENT1, normalFbo);

		multisampleFbo.resolveToFbo(GL30.GL_COLOR_ATTACHMENT2, positionFbo);

		PostProcessing.doPostProcessing(colourFbo.getColourTexture(), normalFbo.getColourTexture(), positionFbo.getColourTexture(), Maths.transformVectorInScreenSpace(sun.getPosition()), camera.getPosition());
		////////////////////////////////////////////////

		GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, positionFbo.getFrameBuffer());

		ByteBuffer pixels = ByteBuffer.allocateDirect(16);

		GL11.glPixelStoref(GL11.GL_PACK_SWAP_BYTES, GL11.GL_PACK_SWAP_BYTES);

		GL11.glReadPixels(Input.getMouseX(), Input.getMouseY(), 1, 1, GL11.GL_RGBA, GL11.GL_FLOAT, pixels);

		FloatBuffer floatBuffer = pixels.asFloatBuffer();

		mousePositionWorldSpace = new Vector4f(floatBuffer.get(0), floatBuffer.get(1), floatBuffer.get(2), floatBuffer.get(3));


	}

	/** Demo only: applies the scripted session at the given time in seconds. */
	public void setDemoTime(float seconds) {
		DemoScript.apply(seconds, calculator.getChunk(), camera);
	}

	public void cleanUp() {
		PostProcessing.cleanUp();
		Loader.cleanUp();
		multisampleFbo.cleanUp();
		colourFbo.cleanUp();
		positionFbo.cleanUp();
		normalFbo.cleanUp();
		MasterRenderer.cleanUp();
	}

}
