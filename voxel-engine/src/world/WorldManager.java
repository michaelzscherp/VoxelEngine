package world;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.opengl.Display;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector2f;
import org.lwjgl.util.vector.Vector3f;
import org.lwjgl.util.vector.Vector4f;

import entities.Camera;
import entities.Entity;
import entities.Light;
import postProcessing.Fbo;
import postProcessing.PostProcessing;
import renderEngine.Loader;
import renderEngine.MasterRenderer;
import toolbox.Maths;
import world.player.OwnPlayer;

public class WorldManager {

	private List<Light> lights = new ArrayList<Light>();

	private RandomGenerator generator = DemoScene.enabled ? new RandomGenerator(DemoScene.SEED) : new RandomGenerator();
	private ChunkCalculator calculator;
	private Camera camera = new Camera(generator);
	private MasterRenderer renderer ;
	private Light sun;
	// Direction (and distance) of the sun relative to the camera. Single source of truth:
	// the light, the visible sun disc and the god-ray center are all derived from it.
	private final Vector3f sunOffset = DemoScene.enabled ? DemoScene.sunOffset() : new Vector3f(14000, 20000, 20000);
	private DemoScene demoScene;
	private Vector3f demoOrigin;

	private OwnPlayer ownPlayer;
	private Fbo fbo;
	private Loader loader = new Loader();

	public WorldManager() {
		if (DemoScene.enabled) {
			MasterRenderer.RED = DemoScene.SKY_COLOUR[0];
			MasterRenderer.GREEN = DemoScene.SKY_COLOUR[1];
			MasterRenderer.BLUE = DemoScene.SKY_COLOUR[2];
			MasterRenderer.AMBIENT = new Vector3f(0.13f, 0.13f, 0.17f);
		}
		sun = new Light(new Vector3f(sunOffset), DemoScene.enabled ? new Vector3f(DemoScene.SUN_COLOUR) : new Vector3f(0.9f, 0.9f, 0.9f));

		lights.add(sun);
		ModelLoader.setAttributes();
		renderer = new MasterRenderer(camera);
		calculator = new ChunkCalculator(camera, renderer, generator);

		float x = 0;

		float height = generator.getHeight(x, x);
		ownPlayer = new OwnPlayer(renderer, generator, new Vector3f(x, height + 7, x));
		fbo = new Fbo(Display.getWidth(), Display.getHeight(), Fbo.DEPTH_TEXTURE);
		PostProcessing.init(loader);
		if (DemoScene.enabled) {
			demoOrigin = new Vector3f(x, height, x);
			demoScene = new DemoScene(generator, demoOrigin);
		}
		updateWorld(0);

	}

	// Projects the sun into texture space [0,1]^2. w <= 0 means it is behind the camera.
	private Vector4f sunPositionClipSpace() {
		Vector4f viewPosition = Matrix4f.transform(Maths.createViewMatrix(camera), new Vector4f(sun.getPosition().x, sun.getPosition().y, sun.getPosition().z, 1), null);
		return Matrix4f.transform(renderer.getProjectionMatrix(), viewPosition, null);
	}

	public void updateWorld(int timeSinceLastFrame) {

		camera.move(timeSinceLastFrame, ownPlayer);
		// Move the sun after the camera, so light, sun disc and god rays use this frame's camera.
		sun.setPosition(Vector3f.add(camera.getPosition(), sunOffset, null));

		// Update the world
		calculator.update();
		ownPlayer.update(timeSinceLastFrame, calculator.getNearChunks(), camera.getYaw());

		if (demoScene != null) {
			for (Entity entity : demoScene.getEntities()) {
				renderer.processNormalMapEntity(entity);
			}
		}

		// Render
		fbo.bindFrameBuffer();
		renderer.render(lights, sun);
		fbo.unbindFrameBuffer();

		Vector4f clip = sunPositionClipSpace();
		Vector2f sunOnScreen = new Vector2f(clip.x / clip.w * 0.5f + 0.5f, clip.y / clip.w * 0.5f + 0.5f);
		float sunIntensity = clip.w > 0 ? 1 : 0;
		PostProcessing.doPostProcessing(fbo.getColourTexture(), fbo.getDepthTexture(), sunOnScreen, sunIntensity, sun.getColour());
	}

	/** Demo only: sets the scripted camera view for the given time in seconds. */
	public void setDemoTime(float seconds) {
		camera.setScriptedView(DemoScene.yaw(seconds), DemoScene.pitch(seconds));
		// Only x and z are scripted; the player's own update keeps it on the ground.
		Vector3f walk = DemoScene.walk(demoOrigin, seconds);
		ownPlayer.getPosition().x = walk.x;
		ownPlayer.getPosition().z = walk.z;
	}

	public void cleanUp() {
		PostProcessing.cleanUp();
		loader.cleanUp();
		fbo.cleanUp();
		renderer.cleanUp();
	}

}
