package radialBlur;


import org.lwjgl.util.vector.Vector2f;

import shaders.ShaderProgram;

public class RadialBlurShader extends ShaderProgram{

	private static final String VERTEX_FILE = "src/radialBlur/radialBlurVertex.txt";
	private static final String FRAGMENT_FILE = "src/radialBlur/radialBlurFragment.txt";
	
	private int location_sunPosition;
	
	protected RadialBlurShader() {
		super(VERTEX_FILE, FRAGMENT_FILE);
	}
	

	protected void loadSunPosition(Vector2f position){
		super.loadVector(location_sunPosition, position);
	}
	
	
	@Override
	protected void getAllUniformLocations() {	
		location_sunPosition = super.getUniformLocation("sunPosition");
	}

	@Override
	protected void bindAttributes() {
		super.bindAttribute(0, "position");
	}
}
