package postProcessing;

import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.util.vector.Vector2f;
import org.lwjgl.util.vector.Vector3f;

import bloom.BrightFilter;
import bloom.CombineFilter;
import gaussianBlur.HorizontalBlur;
import gaussianBlur.VerticalBlur;
import models.RawModel;
import radialBlur.RadialBlur;
import radialBlur.SunFilter;
import renderEngine.Loader;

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
	private static int blurStrength = 16;
	private static int farBlurStrength = 2;

	// God-ray passes run at half resolution: enough for crisp shafts, cheap to blur.
	private static int rayResolution = 2;

	public static final String[] VIEW_MODES = { "final image", "without god rays", "occlusion mask", "god rays only" };
	private static int viewMode = 0;

	public static void init(Loader loader) {
		quad = loader.loadToVAO(POSITIONS, 2);
		contrastChanger = new ContrastChanger();
		brightFilter = new BrightFilter(Display.getWidth() / blurStrength, Display.getHeight() / blurStrength);
		sunFilter = new SunFilter(Display.getWidth() / rayResolution, Display.getHeight() / rayResolution);
		vBlur = new VerticalBlur(Display.getWidth() / blurStrength, Display.getHeight() / blurStrength);
		hBlur = new HorizontalBlur(Display.getWidth() / blurStrength, Display.getHeight() / blurStrength);
		
		vBlur2 = new VerticalBlur(Display.getWidth() / farBlurStrength, Display.getHeight() / farBlurStrength);
		hBlur2 = new HorizontalBlur(Display.getWidth() / farBlurStrength, Display.getHeight() / farBlurStrength);
		
		radialBlur = new RadialBlur(Display.getWidth() / rayResolution, Display.getHeight() / rayResolution);
		combineFilter = new CombineFilter();

	}

	public static void doPostProcessing(int colourTexture, int depthTexture, Vector2f sunPosition, float sunIntensity, Vector3f sunColour) {
		start();

		brightFilter.render(colourTexture);
		sunFilter.render(depthTexture, sunPosition, sunIntensity, sunColour);
		hBlur.render(brightFilter.getOutputTexture());
		vBlur.render(hBlur.getOutputTexture());
		hBlur2.render(colourTexture);
		vBlur2.render(hBlur2.getOutputTexture());
		radialBlur.render(sunFilter.getOutputTexture(), sunPosition);
		combineFilter.render(colourTexture, vBlur.getOutputTexture(), radialBlur.getOutputTexture(), vBlur2.getOutputTexture(),
				sunFilter.getOutputTexture(), viewMode);

		end();
	}

	/** Cycles through the god-ray debug views (final, without rays, mask, rays only). */
	public static String nextViewMode() {
		viewMode = (viewMode + 1) % VIEW_MODES.length;
		return VIEW_MODES[viewMode];
	}

	public static void setViewMode(int mode) {
		viewMode = mode;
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
