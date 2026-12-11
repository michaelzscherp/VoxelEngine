package postProcessingEffects.radialBlur;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.util.vector.Vector2f;
import org.lwjgl.util.vector.Vector3f;

import postProcessing.ImageRenderer;

public class RadialBlur {
	private ImageRenderer renderer;
	private RadialBlurShader shader;
	
	public RadialBlur(int targetFboWidth, int targetFboHeight ){
		shader = new RadialBlurShader();
		shader.start();
		shader.loadTargetWidth(targetFboWidth);
		shader.loadTargetHeight(targetFboHeight);
		shader.stop();
		renderer = new ImageRenderer(targetFboWidth, targetFboHeight);
		
	}
	
	public void render(int texture, Vector2f sunPosition){
		shader.start();
		shader.loadSunPosition(sunPosition);
		GL13.glActiveTexture(GL13.GL_TEXTURE0);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
		renderer.renderQuad();
		shader.stop();
	}
	
	public int getOutputTexture(){
		return renderer.getOutputTexture();
	}
	
	public void cleanUp(){
		renderer.cleanUp();
		shader.cleanUp();
	}

}
