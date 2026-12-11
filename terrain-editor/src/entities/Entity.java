package entities;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.util.vector.Vector3f;

import component.Component;
import component.RenderComponent;
import models.TexturedModel;
import toolbox.Maths;

public class Entity {

	private TexturedModel model;
	private Vector3f position;
	private float rotX, rotY, rotZ;
	private float scale;
	private int ID;
	private List<Component> components = new ArrayList<Component>();

	public Entity(TexturedModel model, Vector3f position, float rotX, float rotY, float rotZ, float scale) {
		this.model = model;
		this.position = position;
		this.rotX = rotX;
		this.rotY = rotY;
		this.rotZ = rotZ;
		this.scale = scale;

		this.ID = Maths.createNewID();
	}

	public Entity(TexturedModel model, Vector3f position) {
		this.model = model;
		this.position = position;
		this.rotX = 0;
		this.rotY = 0;
		this.rotZ = 0;
		this.scale = 1;

		this.ID = Maths.createNewID();

	}

	public void addComponent(Component component) {
		components.add(component);
	}

	public void update() {
		for (Component component : components) {
			component.update();
		}
	}

	public TexturedModel getModel() {
		return model;
	}

	public void setModel(TexturedModel model) {
		this.model = model;
	}

	public Vector3f getPosition() {
		return position;
	}

	public void setPosition(Vector3f position) {
		this.position = position;
	}

	public void increasePosition(Vector3f position2) {
		this.position = new Vector3f(this.position.x + position2.x, this.position.y + position2.y, this.position.z + position2.z);
	}

	public float getRotX() {
		return rotX;
	}

	public void setRotX(float rotX) {
		this.rotX = rotX;
	}

	public float getRotY() {
		return rotY;
	}

	public void setRotY(float rotY) {
		this.rotY = rotY;
	}

	public float getRotZ() {
		return rotZ;
	}

	public void setRotZ(float rotZ) {
		this.rotZ = rotZ;
	}

	public float getScale() {
		return scale;
	}

	public void setScale(float scale) {
		this.scale = scale;
	}

	public List<Component> getComponents() {
		return components;
	}

	public boolean containsComponent(Component component) {
		return this.components.contains(component);
	}

	public int getID() {
		return ID;
	}

}
