package entities;

import org.lwjgl.input.Mouse;
import org.lwjgl.util.vector.Vector3f;

import world.RandomGenerator;
import world.player.OwnPlayer;

public class Camera {
	private Vector3f position = new Vector3f(0, 0, 0);
	private float pitch = 0f;
	private float yaw = 0f;
	private boolean scripted = false;
	private float roll;

	private float dx;
	private float dy;

	private float distanceToPlayer = 4;
	private float offset = distanceToPlayer / 5;

	private RandomGenerator generator;

	public Camera(RandomGenerator generator) {
		this.generator = generator;
	}

	public void move(float frames, OwnPlayer player) {
		distanceToPlayer += Mouse.getDWheel() / 100;
		if (distanceToPlayer < 2) {
			distanceToPlayer = 2;
		} else if (distanceToPlayer > 100) {
			distanceToPlayer = 100;
		}

		offset = distanceToPlayer / 2;
		
		position.x = player.getPosition().x - getxOffset() * distanceToPlayer;
		position.z = player.getPosition().z - getzOffset() * distanceToPlayer;
		position.y = Math.max(player.getPosition().y + offset - getyOffset() * distanceToPlayer, generator.getHeight(position.x, position.z) + 1.5f);

		if (yaw > 360) {
			yaw -= 360;
		} else if (yaw < 0) {
			yaw += 360;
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

	public void setPosition(Vector3f position) {
		this.position = position;
	}

	public Vector3f getPosition() {
		return position;
	}

	// mousemovement
	/** Takes the view from a script (demo) instead of the mouse. */
	public void setScriptedView(float yaw, float pitch) {
		scripted = true;
		this.yaw = yaw;
		this.pitch = pitch;
	}

	public float getPitch() {
		if (scripted) {
			return pitch;
		}
		dy = Mouse.getDY() / 5;
		pitch -= dy;
		if (pitch < -90) {
			pitch = -89.9f;
		} else if (pitch > 90) {
			pitch = 89.9f;
		}
		return pitch;
	}

	public float getYaw() {
		if (scripted) {
			return yaw;
		}
		dx = Mouse.getDX() / 5;
		yaw += dx;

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