package postProcessingEffects.FXAA;



import renderEngine.ShaderProgram;

public class FXAAShader extends ShaderProgram {
	private static final String VERTEX_FILE = "/postProcessingEffects/FXAA/FXAAVertex.txt";
	private static final String FRAGMENT_FILE = "/postProcessingEffects/FXAA/FXAAFragment.txt";

	private int location_colourTexture;
	private int location_width;
	private int location_height;

	protected FXAAShader() {
		super(VERTEX_FILE, FRAGMENT_FILE);
	}

	@Override
	protected void getAllUniformLocations() {
		location_colourTexture = super.getUniformLocation("colourTexture");
		location_height = super.getUniformLocation("height");
		location_width = super.getUniformLocation("width");
		
	}

	protected void connectTextureUnits() {
		super.loadInt(location_colourTexture, 0);

	}
	
	protected void loadScreenSize(int WIDTH, int HEIGHT) {
		super.loadFloat(location_width, WIDTH);
		super.loadFloat(location_height, HEIGHT);

	}


	@Override
	protected void bindAttributes() {
		super.bindAttribute(0, "position");
	}

}
