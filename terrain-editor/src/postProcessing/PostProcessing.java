package postProcessing;

import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.util.vector.Vector2f;
import org.lwjgl.util.vector.Vector3f;

import postProcessingEffects.FXAA.FXAARenderer;
import postProcessingEffects.bloom.BrightFilter;
import postProcessingEffects.bloom.CombineFilter;
import postProcessingEffects.gaussianBlur.HorizontalBlur;
import postProcessingEffects.gaussianBlur.VerticalBlur;
import postProcessingEffects.lighting.Lighting;
import models.RawModel;
import postProcessingEffects.mouseCircle.MouseCircle;
import postProcessingEffects.radialBlur.RadialBlur;
import postProcessingEffects.radialBlur.SunFilter;
import renderEngine.Loader;
import toolbox.Timer;

public class PostProcessing {

	private static final float[] POSITIONS = { -1, 1, -1, -1, 1, 1, 1, -1 };
	private static RawModel quad;

	private static HorizontalBlur hBlur;
	private static VerticalBlur vBlur;

	private static HorizontalBlur hBlur2;
	private static VerticalBlur vBlur2;
	private static ContrastChanger contrastChanger;
	private static BrightFilter brightFilter;
	private static SunFilter sunFilter;
	private static CombineFilter combineFilter;
	private static RadialBlur radialBlur;
	private static Lighting lighting;
	private static MouseCircle mouseCircle;

	private static FXAARenderer fxaaRenderer;
	private static int blurStrength = 16;
	private static int farBlurStrength = 2;

	private static float rayStrength = 2.6f;

	public static void init() {
		quad = Loader.loadToVAO(POSITIONS, 2);
		contrastChanger = new ContrastChanger();
		brightFilter = new BrightFilter(Display.getWidth() / blurStrength, Display.getHeight() / blurStrength);
		sunFilter = new SunFilter(Display.getWidth() / blurStrength, Display.getHeight() / blurStrength);
		vBlur = new VerticalBlur(Display.getWidth() / blurStrength, Display.getHeight() / blurStrength);
		hBlur = new HorizontalBlur(Display.getWidth() / blurStrength, Display.getHeight() / blurStrength);
		lighting = new Lighting(Display.getWidth(), Display.getHeight());
		mouseCircle = new MouseCircle(Display.getWidth(), Display.getHeight());
		fxaaRenderer = new FXAARenderer(Display.getWidth(), Display.getHeight());

		vBlur2 = new VerticalBlur(Display.getWidth() / farBlurStrength, Display.getHeight() / farBlurStrength);
		hBlur2 = new HorizontalBlur(Display.getWidth() / farBlurStrength, Display.getHeight() / farBlurStrength);

		radialBlur = new RadialBlur((int) (Display.getWidth() / rayStrength), (int) (Display.getHeight() / rayStrength));
		combineFilter = new CombineFilter();

	}

	public static void doPostProcessing(int colourTexture, int normalTexture, int positionTexture, Vector2f sunPosition, Vector3f camPos) {
		start();
		lighting.render(colourTexture, normalTexture, positionTexture, camPos);
		fxaaRenderer.render(lighting.getOutputTexture());

		mouseCircle.render(fxaaRenderer.getOutputTexture(), positionTexture);

		combineFilter.render(mouseCircle.getOutputTexture(), vBlur.getOutputTexture(), radialBlur.getOutputTexture(), vBlur2.getOutputTexture());
		
		end();
	}

	public static void cleanUp() {
		contrastChanger.cleanUp();
		vBlur.cleanUp();
		hBlur.cleanUp();
		vBlur2.cleanUp();
		hBlur2.cleanUp();
		brightFilter.cleanUp();
		combineFilter.cleanUp();
		radialBlur.cleanUp();
		sunFilter.cleanUp();
		lighting.cleanUp();
		mouseCircle.cleanUp();
		fxaaRenderer.cleanUp();
	}

	private static void start() {
		GL30.glBindVertexArray(quad.getVaoID());
		GL20.glEnableVertexAttribArray(0);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
	}

	private static void end() {
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		GL20.glDisableVertexAttribArray(0);
		GL30.glBindVertexArray(0);
	}

}
