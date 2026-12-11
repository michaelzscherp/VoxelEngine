package postProcessingEffects.lighting;

import org.lwjgl.util.vector.Vector3f;

import renderEngine.ShaderProgram;

public class LightingShader extends ShaderProgram {
	private static final String VERTEX_FILE = "/postProcessingEffects/lighting/lightingVertex.txt";
	private static final String FRAGMENT_FILE = "/postProcessingEffects/lighting/lightingFragment.txt";

	private int location_colourTexture;
	private int location_normalTexture;
	private int location_positionTexture;
	private int location_camPos;

	protected LightingShader() {
		super(VERTEX_FILE, FRAGMENT_FILE);
	}

	@Override
	protected void getAllUniformLocations() {
		location_colourTexture = super.getUniformLocation("colourTexture");
		location_normalTexture = super.getUniformLocation("normalTexture");
		location_positionTexture = super.getUniformLocation("positionTexture");
		location_camPos  = super.getUniformLocation("cameraPosition");
	}

	
	
	protected void loadCameraPosition(Vector3f camPos){
		super.loadVector(location_camPos, camPos);
	}
	
	protected void connectTextureUnits() {
		super.loadInt(location_colourTexture, 0);
		super.loadInt(location_normalTexture, 1);
		super.loadInt(location_positionTexture, 2);

	}

	@Override
	protected void bindAttributes() {
		super.bindAttribute(0, "position");
	}
}
