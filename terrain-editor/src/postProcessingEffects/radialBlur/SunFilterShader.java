package postProcessingEffects.radialBlur;

import renderEngine.ShaderProgram;

public class SunFilterShader extends ShaderProgram{
	
	private static final String VERTEX_FILE = "/postProcessingEffects/radialBlur/sunFilterVertex.txt";
	private static final String FRAGMENT_FILE = "/postProcessingEffects/radialBlur/sunFilterFragment.txt";
	
	public SunFilterShader() {
		super(VERTEX_FILE, FRAGMENT_FILE);
	}

	@Override
	protected void getAllUniformLocations() {	
	}

	@Override
	protected void bindAttributes() {
		super.bindAttribute(0, "position");
	}

}
