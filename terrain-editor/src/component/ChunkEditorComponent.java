package component;

import org.lwjgl.input.Keyboard;
import org.lwjgl.util.vector.Vector3f;

import entities.Entity;
import main.MainLoop;
import postProcessingEffects.mouseCircle.MouseCircle;
import toolbox.Input;
import world.WorldManager;
import world.chunk.Chunk;

/**
 * Terrain brush. While the terrain is selected, holding the left button raises it under the
 * cursor (with Shift: lowers it); the longer the button is held, the higher it gets.
 */
public class ChunkEditorComponent extends Component {

	// Height change per second at the brush center, the same for every brush size.
	private static final float LIFT_RATE = 120;

	private Chunk chunk;
	private Entity chunkEntity;
	// The click that selects the terrain must not start a stroke: wait until it is released.
	private boolean waitForRelease = true;

	public ChunkEditorComponent(Chunk chunk, Entity chunkEntity) {
		this.chunkEntity = chunkEntity;
		this.chunk = chunk;
	}

	@Override
	public void update() {
		if (MouseCircle.entityID != chunkEntity.getID()) {
			waitForRelease = true;
			return;
		}
		MouseCircle.editable = true;

		if (!Input.isButtonDown(0)) {
			waitForRelease = false;
			return;
		}
		if (waitForRelease || WorldManager.mousePositionWorldSpace.w != chunkEntity.getID()) {
			return;
		}
		float seconds = Math.min(MainLoop.timeSinceLastFrame, 50) / 1000f;
		float direction = Input.isKeyDown(Keyboard.KEY_LSHIFT) ? -1 : 1;
		Vector3f point = new Vector3f(WorldManager.mousePositionWorldSpace.x, WorldManager.mousePositionWorldSpace.y,
				WorldManager.mousePositionWorldSpace.z);
		chunk.updateCurrentTerrain(point, direction * LIFT_RATE * seconds);
	}

}
