package toolbox;

import java.util.HashSet;
import java.util.Set;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/**
 * Mouse and keyboard state for the editor tools. Normally mirrors LWJGL's devices; the demo
 * script drives it instead, so a scripted session behaves exactly like a real one.
 * Mouse coordinates are window pixels with the origin at the bottom left, as in LWJGL.
 */
public class Input {

	private static boolean scripted = false;
	private static int mouseX, mouseY;
	private static final boolean[] buttons = new boolean[2];
	private static final Set<Integer> keys = new HashSet<Integer>();

	/** Called once per frame before the world updates. */
	public static void update() {
		if (!scripted) {
			mouseX = Mouse.getX();
			mouseY = Mouse.getY();
			buttons[0] = Mouse.isButtonDown(0);
			buttons[1] = Mouse.isButtonDown(1);
		}
	}

	public static int getMouseX() {
		return mouseX;
	}

	public static int getMouseY() {
		return mouseY;
	}

	public static boolean isButtonDown(int button) {
		return buttons[button];
	}

	public static boolean isKeyDown(int key) {
		return scripted ? keys.contains(key) : Keyboard.isKeyDown(key);
	}

	public static boolean isScripted() {
		return scripted;
	}

	/** Script only: sets the full input state for this frame. */
	public static void setScripted(int x, int y, boolean leftButton, int... pressedKeys) {
		scripted = true;
		mouseX = x;
		mouseY = y;
		buttons[0] = leftButton;
		buttons[1] = false;
		keys.clear();
		for (int key : pressedKeys) {
			keys.add(key);
		}
	}
}
