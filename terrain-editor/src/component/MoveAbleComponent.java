package component;

import toolbox.Input;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector3f;

import entities.Camera;
import entities.Entity;
import postProcessingEffects.mouseCircle.MouseCircle;
import renderEngine.MasterRenderer;
import toolbox.Maths;

public class MoveAbleComponent extends Component {

	private Entity entity;

	public MoveAbleComponent(Entity entity) {
		this.entity = entity;
	}

	@Override
	public void update() {
		if (MouseCircle.entityID == entity.getID()) {

			Matrix4f viewMatrix = MasterRenderer.getViewMatrix();
			Matrix4f projectionMatrix = MasterRenderer.getProjectionMatrix();

			MouseCircle.selectedPosition = Maths.transformVectorInScreenSpace(entity.getPosition());

			MouseCircle.xArrowPosition = Maths.transformVectorInScreenSpace(new Vector3f(entity.getPosition().x + 50, entity.getPosition().y, entity.getPosition().z));

			if (Input.isKeyDown(Keyboard.KEY_NUMPAD8)) {

				entity.increasePosition(new Vector3f(0, 0, -1));

			}
			if (Input.isKeyDown(Keyboard.KEY_NUMPAD2)) {

				entity.increasePosition(new Vector3f(0, 0, 1));

			}

			if (Input.isKeyDown(Keyboard.KEY_NUMPAD9)) {

				entity.increasePosition(new Vector3f(0, 1, 0));

			}
			if (Input.isKeyDown(Keyboard.KEY_NUMPAD7)) {

				entity.increasePosition(new Vector3f(0, -1, 0));

			}

		}
	}

}
