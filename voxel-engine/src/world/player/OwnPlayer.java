package world.player;

import java.util.HashMap;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.util.vector.Vector3f;

import entities.Entity;
import models.TexturedModel;
import renderEngine.MasterRenderer;
import world.ModelLoader;
import world.RandomGenerator;
import world.chunk.Chunk;

public class OwnPlayer {

	private final float height = 1.5f;
	private Vector3f position;
	private float yaw;
	private float offset = 1.3f;

	// Units are world units and milliseconds.
	private float ySpeed = 0;
	private final float jumpSpeed = 0.016f; // about 3 units high
	private float gravity;
	private final float normalGravity = 0.00004f; // 40 units/s^2
	private final float flySpeed = 0.05f;
	private final float stepHeight = 0.6f;
	private boolean airborn = false;
	private float runSpeed = 0.01f;
	private float movementSpeed;

	private MasterRenderer renderer;
	private RandomGenerator generator;

	private Entity playerEntity;;
	private Player player;

	private HashMap<Integer, Chunk> chunks;

	private float rotation = 0.2f;

	public OwnPlayer(MasterRenderer renderer, RandomGenerator generator, Vector3f position) {
		this.generator = generator;
		this.position = position;
		this.renderer = renderer;
		player = new Player();

	}

	public void update(int timeSinceLastFrame, HashMap<Integer, Chunk> chunks, float yaw) {
		this.chunks = chunks;
		this.yaw = yaw;

		move(timeSinceLastFrame);
	}

	public void printPos() {
		System.out.println("-------------------------");
		System.out.println("---Position:-------------");
		System.out.println("--X: " + position.x);
		System.out.println("--Y: " + position.y);
		System.out.println("--Z: " + position.z);
		System.out.println("-------------------------");
	}

	private void move(int timeSinceLastFrame) {
		// Long frames (window drag, loading) would launch the player; clamp the step.
		int dt = Math.min(timeSinceLastFrame, 50);
		movementSpeed = dt * runSpeed;
		gravity = dt * normalGravity;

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

		float ground = generator.getHeight(position.x, position.z) + offset;
		boolean flyUp = Keyboard.isKeyDown(Keyboard.KEY_Q);
		boolean flyDown = Keyboard.isKeyDown(Keyboard.KEY_E);

		if (flyUp || flyDown) {
			// Flying: gravity is suspended while Q/E is held, released keys let the player fall.
			ySpeed = 0;
			airborn = true;
			position.y += (flyUp ? 1 : -1) * dt * flySpeed;
		} else {
			if (!airborn && Keyboard.isKeyDown(Keyboard.KEY_SPACE)) {
				ySpeed = jumpSpeed;
				airborn = true;
			}
			if (airborn) {
				ySpeed -= gravity;
				position.y += ySpeed * dt;
			}
		}

		if (position.y <= ground) {
			// Landed, or walked uphill.
			position.y = ground;
			ySpeed = 0;
			airborn = false;
		} else if (!airborn) {
			// Walking downhill: follow small steps, fall from larger drops.
			if (position.y - ground < stepHeight) {
				position.y = ground;
			} else {
				airborn = true;
			}
		}

		if (Keyboard.isKeyDown(Keyboard.KEY_G)) {
			position.y = ground;
			ySpeed = 0;
			airborn = false;
		}
	}

	public float getHeight() {
		return height;
	}

	public Vector3f getPosition() {
		return position;
	}

	public float getYaw() {
		return yaw;
	}

	public float getySpeed() {
		return ySpeed;
	}

	public float getJumpSpeed() {
		return jumpSpeed;
	}

	public float getGravity() {
		return gravity;
	}

	public float getNormalGravity() {
		return normalGravity;
	}

	public boolean isAirborn() {
		return airborn;
	}

	public float getRunSpeed() {
		return runSpeed;
	}

	public float getMovementSpeed() {
		return movementSpeed;
	}

	public MasterRenderer getRenderer() {
		return renderer;
	}

	public HashMap<Integer, Chunk> getChunks() {
		return chunks;
	}

}
