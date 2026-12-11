package component;



import entities.Entity;

import renderEngine.MasterRenderer;

public class RenderComponent extends Component {

	private boolean visibility = true;
	private Entity entity;

	public RenderComponent(Entity entity) {

		this.entity = entity;

	}

	@Override
	public void update() {
		if (visibility) {

			MasterRenderer.processNormalMapEntity(entity);
		}

	}

}
