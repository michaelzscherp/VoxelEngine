package bloom;

import org.lwjgl.util.vector.Vector3f;

import shaders.ShaderProgram;

public class CombineShader extends ShaderProgram {

	private static final String VERTEX_FILE = "src/bloom/simpleVertex.txt";
	private static final String FRAGMENT_FILE = "src/bloom/combineFragment.txt";

	private int location_colourTexture;
	private int location_highlightTexture;
	private int location_godrayTexture;
	private int location_blurTexture;
	private int location_skyColour;
	private int location_maskTexture;
	private int location_viewMode;

	protected CombineShader() {
		super(VERTEX_FILE, FRAGMENT_FILE);
	}

	@Override
	public void getAllUniformLocations() {
		location_colourTexture = super.getUniformLocation("colourTexture");
		location_highlightTexture = super.getUniformLocation("highlightTexture");
		location_godrayTexture = super.getUniformLocation("godrayTexture");
		location_blurTexture = super.getUniformLocation("blurTexture");
		location_skyColour = super.getUniformLocation("skyColour");
		location_maskTexture = super.getUniformLocation("maskTexture");
		location_viewMode = super.getUniformLocation("viewMode");
	}

	protected void connectTextureUnits() {
		super.loadInt(location_colourTexture, 0);
		super.loadInt(location_highlightTexture, 1);
		super.loadInt(location_godrayTexture, 2);
		super.loadInt(location_blurTexture, 3);
		super.loadInt(location_maskTexture, 4);
	}

	public void loadViewMode(int mode) {
		super.loadInt(location_viewMode, mode);
	}

	public void loadSkyColour(float r, float g, float b) {
		super.loadVector(location_skyColour, new Vector3f(r, g, b));
	}
	
	
	@Override
	protected void bindAttributes() {
		super.bindAttribute(0, "position");
	}

}
