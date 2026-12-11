package entities;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.util.vector.Vector3f;

import world.WorldManager;

public class Camera {
	private Vector3f position = new Vector3f(0, 0, 0);
	private float pitch = 0f;
	private float yaw = 0f;
	private float roll;

	// Units are blocks and milliseconds.
	private final float playerWidth = 0.63f; // kept for block placement checks
	private final float halfWidth = 0.3f;
	private final float headroom = 0.15f;
	private final float croachingPlayerHeight = 1.2f;
	private final float standingPlayerHeight = 1.53f;
	private float playerHeight = standingPlayerHeight;
	private static final float STEP = 0.05f;

	private WorldManager world;

	private float ySpeed = 0;
	private final float jumpPower = 0.3f / 60; // about 1.25 blocks high
	private float gravity;
	private final float normalGravity = 0.00001f;
	private final float maxFallSpeed = 0.05f;
	private boolean airborn = true;
	private boolean croached = false;
	private float runSpeed = 0.01f;
	private float movementSpeed;

	public Camera(Vector3f position) {
		this.position = position;
	}

	public void move(float frames, WorldManager world) {
		this.world = world;
		// Long frames (loading, window drag) would let the player tunnel; clamp the step.
		float dt = Math.min(frames, 50);
		movementSpeed = dt * runSpeed;
		gravity = dt * normalGravity;

		float dx = 0, dz = 0;
		float sin = (float) Math.sin(Math.toRadians(yaw)), cos = (float) Math.cos(Math.toRadians(yaw));
		if (Keyboard.isKeyDown(Keyboard.KEY_W)) { dx += sin; dz -= cos; }
		if (Keyboard.isKeyDown(Keyboard.KEY_S)) { dx -= sin; dz += cos; }
		if (Keyboard.isKeyDown(Keyboard.KEY_D)) { dx += cos; dz += sin; }
		if (Keyboard.isKeyDown(Keyboard.KEY_A)) { dx -= cos; dz -= sin; }
		moveAxis(0, dx * movementSpeed);
		moveAxis(2, dz * movementSpeed);

		boolean flyUp = Keyboard.isKeyDown(Keyboard.KEY_Q);
		boolean flyDown = Keyboard.isKeyDown(Keyboard.KEY_E);
		float dy;
		if (flyUp || flyDown) {
			// Flying: gravity is suspended while Q/E is held; collisions still apply.
			ySpeed = 0;
			dy = (flyUp ? 1 : -1) * movementSpeed;
		} else {
			if (Keyboard.isKeyDown(Keyboard.KEY_SPACE) && !airborn) {
				ySpeed = jumpPower;
			}
			ySpeed = Math.max(ySpeed - gravity, -maxFallSpeed);
			dy = ySpeed * dt;
		}
		boolean blocked = moveAxis(1, dy);
		if (blocked) {
			ySpeed = 0;
		}
		// Standing means: the last downward step hit a block.
		airborn = !(blocked && dy < 0);

		if (Keyboard.isKeyDown(Keyboard.KEY_LCONTROL)) {
			if (!croached) {
				// Crouching lowers the eyes; the feet stay where they are.
				croached = true;
				playerHeight = croachingPlayerHeight;
				position.y -= standingPlayerHeight - croachingPlayerHeight;
			}
		} else if (croached) {
			playerHeight = standingPlayerHeight;
			position.y += standingPlayerHeight - croachingPlayerHeight;
			croached = false;
			if (collides()) {
				// No room to stand up yet.
				playerHeight = croachingPlayerHeight;
				position.y -= standingPlayerHeight - croachingPlayerHeight;
				croached = true;
			}
		}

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

	// Moves along one axis (0 = x, 1 = y, 2 = z) in small steps and stops in front
	// of the first solid block. Returns true if the movement was blocked.
	private boolean moveAxis(int axis, float delta) {
		int steps = (int) Math.ceil(Math.abs(delta) / STEP);
		for (int i = 0; i < steps; i++) {
			float step = Math.signum(delta) * Math.min(STEP, Math.abs(delta) - i * STEP);
			addToAxis(axis, step);
			if (collides()) {
				addToAxis(axis, -step);
				return true;
			}
		}
		return false;
	}

	private void addToAxis(int axis, float value) {
		if (axis == 0) position.x += value;
		else if (axis == 1) position.y += value;
		else position.z += value;
	}

	// The player is a box around the eye position: halfWidth to the sides,
	// playerHeight down to the feet and headroom above the eyes. A block at
	// (bx, by, bz) fills the unit cube [bx, bx + 1] x [by, by + 1] x [bz, bz + 1].
	public boolean collides() {
		if (world == null) {
			return false;
		}
		int minX = (int) Math.floor(position.x - halfWidth), maxX = (int) Math.ceil(position.x + halfWidth) - 1;
		int minY = (int) Math.floor(position.y - playerHeight), maxY = (int) Math.ceil(position.y + headroom) - 1;
		int minZ = (int) Math.floor(position.z - halfWidth), maxZ = (int) Math.ceil(position.z + halfWidth) - 1;
		for (int x = minX; x <= maxX; x++) {
			for (int y = minY; y <= maxY; y++) {
				for (int z = minZ; z <= maxZ; z++) {
					if (world.isSolid(x, y, z)) {
						return true;
					}
				}
			}
		}
		return false;
	}

	public void setPosition(Vector3f position) {
		this.position = position;
	}

	public Vector3f getPosition() {
		return position;
	}

	// mousemovement
	public float getPitch() {
		float dy = Mouse.getDY() / 5;
		pitch -= dy;
		if (pitch < -90) {
			pitch = -89.9f;
		} else if (pitch > 90) {
			pitch = 89.9f;
		}
		return pitch;
	}

	public float getYaw() {
		float dx = Mouse.getDX() / 5;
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

	public float getPlayerWidth() {
		return playerWidth;
	}

	public float getPlayerHeight() {
		return playerHeight;
	}

}