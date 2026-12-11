package sky;

import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector3f;

import entities.Camera;
import renderEngine.ShaderProgram;
import toolbox.Maths;

public class SkyShader extends ShaderProgram {

	private static final String VERTEX_FILE = "/sky/SkyVertexShader.txt";
	private static final String FRAGMENT_FILE = "/sky/SkyFragmentShader.txt";

	private int location_transformationViewMatrix;
	private int location_projectionMatrix;
	private int location_skyColour;
	
	
	public SkyShader() {
		super(VERTEX_FILE, FRAGMENT_FILE);
	}

	@Override
	protected void bindAttributes() {
		super.bindAttribute(0, "position");
		super.bindAttribute(1, "textureCoordinates");
		super.bindAttribute(2, "normal");
	}

	@Override
	protected void getAllUniformLocations() {
		location_transformationViewMatrix = super.getUniformLocation("transformationViewMatrix");
		location_projectionMatrix = super.getUniformLocation("projectionMatrix");
		location_skyColour = super.getUniformLocation("skyColour");

		
		
		
		
		
	}
	
	protected void loadSkyColour(Vector3f skyColour){
		super.loadVector(location_skyColour, skyColour);
	}

	
	

	protected void loadTransformationViewMatrix(Matrix4f matrix) {
		super.loadMatrix(location_transformationViewMatrix, matrix);
	}



	protected void loadProjectionMatrix(Matrix4f projection) {
		super.loadMatrix(location_projectionMatrix, projection);
	}

}