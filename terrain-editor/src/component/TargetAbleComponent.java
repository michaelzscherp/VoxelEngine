package component;

import toolbox.Input;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import postProcessingEffects.mouseCircle.MouseCircle;
import world.WorldManager;

public class TargetAbleComponent extends Component {

	private boolean targetable;
	private int ID;

	public TargetAbleComponent(boolean targetable, int ID) {
		this.ID = ID;
		this.targetable = targetable;
	}

	@Override
	public void update() {
		
		if(WorldManager.mousePositionWorldSpace.w == ID && Input.isButtonDown(0) && MouseCircle.entityID == 0){
			MouseCircle.entityID = ID;
		} 
	
		
	}

}
