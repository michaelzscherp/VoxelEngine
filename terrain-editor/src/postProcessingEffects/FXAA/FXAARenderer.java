package postProcessingEffects.FXAA;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.util.vector.Vector3f;

import postProcessing.ImageRenderer;


public class FXAARenderer {
	private ImageRenderer renderer;
	private FXAAShader shader;

	public FXAARenderer(int targetFboWidth, int targetFboHeight) {
		shader = new FXAAShader();
		shader.start();
		shader.connectTextureUnits();
		shader.loadScreenSize(targetFboWidth, targetFboHeight);
		shader.stop();
		renderer = new ImageRenderer(targetFboWidth, targetFboHeight);
	}

	public void render(int colourTexture) {
		shader.start();
		GL13.glActiveTexture(GL13.GL_TEXTURE0);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, colourTexture);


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
