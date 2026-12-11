package radialBlur;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.util.vector.Vector2f;
import org.lwjgl.util.vector.Vector3f;

import postProcessing.ImageRenderer;

/** Renders the god-ray occlusion mask: glowing sky around the sun, black geometry. */
public class SunFilter {

	private ImageRenderer renderer;
	private SunFilterShader shader;
	private final float aspectRatio;

	public SunFilter(int width, int height) {
		shader = new SunFilterShader();
		shader.start();
		shader.connectTextureUnits();
		shader.stop();
		renderer = new ImageRenderer(width, height);
		aspectRatio = (float) width / height;
	}

	public void render(int depthTexture, Vector2f sunPosition, float intensity, Vector3f sunColour) {
		shader.start();
		shader.loadSun(sunPosition, aspectRatio, intensity, sunColour);
		GL13.glActiveTexture(GL13.GL_TEXTURE0);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, depthTexture);
		renderer.renderQuad();
		shader.stop();
	}

	public int getOutputTexture() {
		return renderer.getOutputTexture();
	}

	public void cleanUp() {
		renderer.cleanUp();
		shader.cleanUp();
	}

}
