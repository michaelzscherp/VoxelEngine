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

	private float ySpeed = 0;
	private float jumpPower = 0.003f / 60;
	private float gravity;
	private float normalGravity = 0.000000001f;// (0.0001f)
	private boolean airborn = false;
	private float runSpeed = 0.1f; // max 2 * playerWidth
	private float movementSpeed; 

	private HashMap<Integer, Chunk> chunks;

	private float rotation = 0.2f;

	public OwnPlayer( Vector3f position) {
		this.position = position;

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

		movementSpeed = timeSinceLastFrame * runSpeed;
		gravity = timeSinceLastFrame * normalGravity;

		if (Keyboard.isKeyDown(Keyboard.KEY_SPACE)) {

			if (!airborn) {
				this.ySpeed = jumpPower;
				airborn = true;

			}

		}
		if (Keyboard.isKeyDown(Keyboard.KEY_G)) {

			airborn = false;
			ySpeed = 0;

		}

		ySpeed -= gravity;
		float y = ySpeed * timeSinceLastFrame;

		if (position.y + y > 0+ offset) {
			position.y += y;
		} else {
			ySpeed = 0;
			position.y = 0 + offset;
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

	public float getJumpPower() {
		return jumpPower;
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

	public HashMap<Integer, Chunk> getChunks() {
		return chunks;
	}

}
