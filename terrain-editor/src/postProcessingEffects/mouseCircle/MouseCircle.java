package postProcessingEffects.mouseCircle;

import toolbox.Input;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector2f;
import org.lwjgl.util.vector.Vector3f;

import postProcessing.ImageRenderer;
import world.WorldManager;

public class MouseCircle {

	private ImageRenderer renderer;
	private MouseCircleShader shader;
	public static float radius = 200;
	public static float entityID = 0;
	public static boolean editable = false;
	public static Vector2f selectedPosition = new Vector2f(0,0);
	public static Vector2f xArrowPosition = new Vector2f(0,0);

	public MouseCircle(int targetFboWidth, int targetFboHeight) {
		shader = new MouseCircleShader();
		shader.start();
		shader.connectTextureUnits();
		shader.loadDisplaySize(targetFboWidth, targetFboHeight);
		shader.stop();
		renderer = new ImageRenderer(targetFboWidth, targetFboHeight);
	}

	public void render(int colourTexture, int positionTexture) {
		if (Input.isKeyDown(Keyboard.KEY_RETURN)) {

			MouseCircle.entityID = 0;
			MouseCircle.editable = false;
		}

		shader.start();
		GL13.glActiveTexture(GL13.GL_TEXTURE0);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, colourTexture);
		GL13.glActiveTexture(GL13.GL_TEXTURE1);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, positionTexture);
		shader.loadRadius(radius);
		shader.loadMousePosition(WorldManager.mousePositionWorldSpace);
		shader.loadSelectedID(entityID);
		shader.loadEditable(editable);
		shader.loadSelectedPosition(selectedPosition);
		shader.loadXArrow(xArrowPosition);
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
