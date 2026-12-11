package postProcessingEffects.mouseCircle;

import org.lwjgl.util.vector.Vector2f;
import org.lwjgl.util.vector.Vector3f;
import org.lwjgl.util.vector.Vector4f;

import renderEngine.ShaderProgram;

public class MouseCircleShader extends ShaderProgram {
	private static final String VERTEX_FILE = "/postProcessingEffects/mouseCircle/mouseCircleVertex.txt";
	private static final String FRAGMENT_FILE = "/postProcessingEffects/mouseCircle/mouseCircleFragment.txt";

	private int location_colourTexture;
	private int location_positionTexture;
	private int location_mousePos;
	private int location_radius;
	private int location_width;
	private int location_height;
	private int location_entityID;
	private int location_editable;
	private int location_xArrow;
	private int location_selectedPosition;

	protected MouseCircleShader() {
		super(VERTEX_FILE, FRAGMENT_FILE);
	}

	@Override
	protected void getAllUniformLocations() {
		location_colourTexture = super.getUniformLocation("colourTexture");
		location_positionTexture = super.getUniformLocation("positionTexture");
		location_mousePos = super.getUniformLocation("mousePosition");
		location_radius = super.getUniformLocation("radius");
		location_width = super.getUniformLocation("width");
		location_height = super.getUniformLocation("height");
		location_entityID = super.getUniformLocation("entityID");
		location_editable = super.getUniformLocation("editable");
		location_xArrow = super.getUniformLocation("xArrow");
		location_selectedPosition = super.getUniformLocation("selectedPosition");

	}

	protected void loadMousePosition(Vector4f mousePos) {
		super.loadVector(location_mousePos, mousePos);
	}

	protected void loadEditable(boolean editable) {
		super.loadBoolean(location_editable, editable);
	}

	protected void loadRadius(float radius) {
		super.loadFloat(location_radius, radius);
	}

	protected void loadXArrow(Vector2f position) {
		super.loadVector(location_xArrow, position);
	}

	protected void loadSelectedPosition(Vector2f position) {
		super.loadVector(location_selectedPosition, position);
	}

	protected void loadSelectedID(float entityID) {
		super.loadFloat(location_entityID, entityID);
	}

	protected void connectTextureUnits() {
		super.loadInt(location_colourTexture, 0);
		super.loadInt(location_positionTexture, 1);

	}

	protected void loadDisplaySize(float width, float height) {
		super.loadFloat(location_width, width);
		super.loadFloat(location_height, height);

	}

	@Override
	protected void bindAttributes() {
		super.bindAttribute(0, "position");
	}
}
