package radialBlur;

import org.lwjgl.util.vector.Vector2f;
import org.lwjgl.util.vector.Vector3f;

import shaders.ShaderProgram;

public class SunFilterShader extends ShaderProgram {

	private static final String VERTEX_FILE = "src/radialBlur/sunFilterVertex.txt";
	private static final String FRAGMENT_FILE = "src/radialBlur/sunFilterFragment.txt";

	private int location_depthTexture;
	private int location_sunPosition;
	private int location_aspectRatio;
	private int location_intensity;
	private int location_sunColour;

	public SunFilterShader() {
		super(VERTEX_FILE, FRAGMENT_FILE);
	}

	@Override
	protected void getAllUniformLocations() {
		location_depthTexture = super.getUniformLocation("depthTexture");
		location_sunPosition = super.getUniformLocation("sunPosition");
		location_aspectRatio = super.getUniformLocation("aspectRatio");
		location_intensity = super.getUniformLocation("intensity");
		location_sunColour = super.getUniformLocation("sunColour");
	}

	protected void connectTextureUnits() {
		super.loadInt(location_depthTexture, 0);
	}

	protected void loadSun(Vector2f position, float aspectRatio, float intensity, Vector3f colour) {
		super.loadVector(location_sunPosition, position);
		super.loadFloat(location_aspectRatio, aspectRatio);
		super.loadFloat(location_intensity, intensity);
		super.loadVector(location_sunColour, colour);
	}

	@Override
	protected void bindAttributes() {
		super.bindAttribute(0, "position");
	}

}
