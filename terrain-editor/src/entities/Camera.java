package entities;

import toolbox.Input;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.util.vector.Vector3f;

import postProcessingEffects.mouseCircle.MouseCircle;
import world.RandomGenerator;
import world.player.OwnPlayer;

public class Camera {
	// Start with an angled overview of the terrain and the blocks.
	private Vector3f position = new Vector3f(0, 350, 800);
	private float pitch = 25f;
	private float yaw = 0f;
	private float roll;

	private float distanceToPlayer = 0;
	private float offset = distanceToPlayer / 5;

	public static float dx = 0;
	public static float dy = 0;

	public Camera() {

	}

	public void move(float frames, OwnPlayer player) {
		
		dx = Mouse.getDX();
		dy = Mouse.getDY();
		
		if (distanceToPlayer < 2) {
			distanceToPlayer = 2;
		} else if (distanceToPlayer > 100) {
			distanceToPlayer = 100;
		}

		offset = distanceToPlayer / 2;

		float movementSpeed = (0.1f * frames);

		if (Input.isButtonDown(1)) {

			pitch -= dy / 5;

			if (pitch < -90) {
				pitch = -89.9f;
			} else if (pitch > 90) {
				pitch = 89.9f;
			}

			yaw += dx / 5;

			if (yaw > 360) {
				yaw -= 360;
			} else if (yaw < 0) {
				yaw += 360;
			}
			Mouse.setGrabbed(true);

		} else if (!Input.isScripted()) {
			MouseCircle.radius += Mouse.getDWheel() / 10;
			if (MouseCircle.radius < 30) {
				MouseCircle.radius = 30;
			} else if (MouseCircle.radius > 800) {
				MouseCircle.radius = 800;
			}

			Mouse.setGrabbed(false);
		}

		if (Keyboard.isKeyDown(Keyboard.KEY_W)) {

			position.x += movementSpeed * Math.sin(Math.toRadians(yaw));
			position.z -= movementSpeed * Math.cos(Math.toRadians(yaw));

		}

		if (Keyboard.isKeyDown(Keyboard.KEY_S)) {

			position.x -= movementSpeed * Math.sin(Math.toRadians(yaw));
			position.z += movementSpeed * Math.cos(Math.toRadians(yaw));

		}

		if (Keyboard.isKeyDown(Keyboard.KEY_D)) {

			position.x += movementSpeed * Math.cos(Math.toRadians(yaw));
			position.z += movementSpeed * Math.sin(Math.toRadians(yaw));

		}
		if (Keyboard.isKeyDown(Keyboard.KEY_A)) {

			position.x -= movementSpeed * Math.cos(Math.toRadians(yaw));
			position.z -= movementSpeed * Math.sin(Math.toRadians(yaw));

		}

		if (Keyboard.isKeyDown(Keyboard.KEY_Q)) {
			position.y += movementSpeed * 10;
		}
		if (Keyboard.isKeyDown(Keyboard.KEY_E)) {
			position.y -= movementSpeed * 10;
		}

	}

	public void printPos() {
		System.out.println("-------------------------");
		System.out.println("---Position:-------------");
		System.out.println("--X: " + position.x);
		System.out.println("--Y: " + position.y);
		System.out.println("--Z: " + position.z);
		System.out.println("Yaw: " + yaw);
		System.out.println("Pit: " + pitch);
		System.out.println("-------------------------");
	}

	/** Demo only: places the camera from a script. */
	public void setView(Vector3f position, float yaw, float pitch) {
		this.position = position;
		this.yaw = yaw;
		this.pitch = pitch;
	}

	public void setPosition(Vector3f position) {
		this.position = position;
	}

	public Vector3f getPosition() {
		return position;
	}

	// mousemovement
	public float getPitch() {

		return pitch;
	}

	public float getYaw() {

		return yaw;
	}

	public float getRoll() {
		return roll;
	}

	public float getxOffset() {
		return (float) (Math.sin(Math.toRadians(yaw)) * Math.cos(Math.toRadians(pitch)));
	}

	public float getyOffset() {
		return (float) (-Math.sin(Math.toRadians(pitch)));
	}

	public float getzOffset() {
		return (float) (-Math.cos(Math.toRadians(yaw)) * Math.cos(Math.toRadians(pitch)));
	}

	public float getxOffset(float offset) {
		return (float) (Math.sin(Math.toRadians(yaw + offset)) * Math.cos(Math.toRadians(pitch + offset)));
	}

	public float getyOffset(float offset) {
		return (float) (-Math.sin(Math.toRadians(pitch + offset)));
	}

	public float getzOffset(float offset) {
		return (float) (-Math.cos(Math.toRadians(yaw + offset)) * Math.cos(Math.toRadians(pitch + offset)));
	}

}