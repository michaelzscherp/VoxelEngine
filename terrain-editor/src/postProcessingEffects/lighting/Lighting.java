package postProcessingEffects.lighting;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.util.vector.Vector3f;

import postProcessing.ImageRenderer;

public class Lighting {
	private ImageRenderer renderer;
	private LightingShader shader;

	public Lighting(int targetFboWidth, int targetFboHeight) {
		shader = new LightingShader();
		shader.start();
		shader.connectTextureUnits();
		shader.stop();
		renderer = new ImageRenderer(targetFboWidth, targetFboHeight);
	}

	public void render(int colourTexture, int normalTexture, int positionTexture, Vector3f camPos) {
		shader.start();
		GL13.glActiveTexture(GL13.GL_TEXTURE0);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, colourTexture);
		GL13.glActiveTexture(GL13.GL_TEXTURE1);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, normalTexture);
		GL13.glActiveTexture(GL13.GL_TEXTURE2);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, positionTexture);
		shader.loadCameraPosition(camPos);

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
