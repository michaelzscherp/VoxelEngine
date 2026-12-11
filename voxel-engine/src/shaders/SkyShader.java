package shaders;

import org.lwjgl.util.vector.Matrix4f;

import entities.Camera;
import toolbox.Maths;

public class SkyShader extends ShaderProgram {

	private static final String VERTEX_FILE = "src/shaders/SkyVertexShader.txt";
	private static final String FRAGMENT_FILE = "src/shaders/SkyFragmentShader.txt";

	private int location_transformationViewMatrix;
	private int location_projectionMatrix;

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

		
	}


	public void loadTransformationViewMatrix(Matrix4f matrix) {
		super.loadMatrix(location_transformationViewMatrix, matrix);
	}



	public void loadProjectionMatrix(Matrix4f projection) {
		super.loadMatrix(location_projectionMatrix, projection);
	}

}