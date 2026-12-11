package world;

import java.util.List;
import org.lwjgl.util.vector.Vector3f;
import entities.Light;

public class WorldCreator {

	

	public List<Light> createLights(List<Light> lights) {

		lights.add(new Light(new Vector3f(1000, 5000, -2000), new Vector3f(1.1f, 1f, 1f)));

		return lights;
	}

}
