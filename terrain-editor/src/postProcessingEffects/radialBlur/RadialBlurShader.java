package postProcessingEffects.radialBlur;


import org.lwjgl.util.vector.Vector2f;

import renderEngine.ShaderProgram;

public class RadialBlurShader extends ShaderProgram{

	private static final String VERTEX_FILE = "/postProcessingEffects/radialBlur/radialBlurVertex.txt";
	private static final String FRAGMENT_FILE = "/postProcessingEffects/radialBlur/radialBlurFragment.txt";
	
	private int location_targetHeight;
	private int location_targetWidth;
	private int location_sunPosition;
	
	protected RadialBlurShader() {
		super(VERTEX_FILE, FRAGMENT_FILE);
	}
	
	protected void loadTargetHeight(float height){
		super.loadFloat(location_targetHeight, height);
	}
	

	protected void loadTargetWidth(float width){
		super.loadFloat(location_targetWidth, width);
	}
	

	protected void loadSunPosition(Vector2f position){
		super.loadVector(location_sunPosition, position);
	}
	
	
	@Override
	protected void getAllUniformLocations() {	
		location_targetHeight = super.getUniformLocation("targetHeight");
		location_targetWidth = super.getUniformLocation("targetWidth");
		location_sunPosition = super.getUniformLocation("sunPosition");
	}

	@Override
	protected void bindAttributes() {
		super.bindAttribute(0, "position");
	}
}
