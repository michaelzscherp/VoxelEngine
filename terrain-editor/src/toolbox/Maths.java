package toolbox;

import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector2f;
import org.lwjgl.util.vector.Vector3f;
import org.lwjgl.util.vector.Vector4f;

import entities.Camera;
import renderEngine.MasterRenderer;

public class Maths {

	private static int ID_POINTER = 0;

	public static Matrix4f createTransformationMatrix(Vector3f translation, float rx, float ry, float rz, float scale) {
		Matrix4f matrix = new Matrix4f();
		matrix.setIdentity();
		Matrix4f.translate(translation, matrix, matrix);
		Matrix4f.rotate((float) Math.toRadians(rx), new Vector3f(1, 0, 0), matrix, matrix);
		Matrix4f.rotate((float) Math.toRadians(ry), new Vector3f(0, 1, 0), matrix, matrix);
		Matrix4f.rotate((float) Math.toRadians(rz), new Vector3f(0, 0, 1), matrix, matrix);
		Matrix4f.scale(new Vector3f(scale, scale, scale), matrix, matrix);

		return matrix;

	}

	public static Vector2f transformVectorInScreenSpace(Vector3f vector) {

		Vector4f position = Matrix4f.transform(MasterRenderer.getProjectionMatrix(),
				Matrix4f.transform(MasterRenderer.getViewMatrix(), new Vector4f(vector.x, vector.y, vector.z, 1), null), null);

		position.x /= position.w;
		position.y /= position.w;

		return new Vector2f((position.x * 0.5f + 0.5f), (position.y * 0.5f + 0.5f));

	}

	public static Matrix4f createViewMatrix(Camera camera) {

		Matrix4f viewMatrix = new Matrix4f();
		viewMatrix.setIdentity();
		Matrix4f.rotate((float) Math.toRadians(camera.getPitch()), new Vector3f(1, 0, 0), viewMatrix, viewMatrix);
		Matrix4f.rotate((float) Math.toRadians(camera.getYaw()), new Vector3f(0, 1, 0), viewMatrix, viewMatrix);
		Vector3f cameraPos = camera.getPosition();
		Vector3f negativeCameraPos = new Vector3f(-cameraPos.x, -cameraPos.y, -cameraPos.z);
		Matrix4f.translate(negativeCameraPos, viewMatrix, viewMatrix);
		return viewMatrix;

	}

	public static int getChunkID(float x, float z) {
		x /= 100;
		z /= 100;

		return ((int) (x) + (int) (z) * 10000);

	}

	public static int createNewID() {
		ID_POINTER++;
		return ID_POINTER;
	}

	public static float getDistance(Vector3f a, Vector3f b) {
		return (float) Math.sqrt(Math.pow(a.x - b.x, 2) + Math.pow(a.y - b.y, 2) + Math.pow(a.z - b.z, 2));
	}

	public static int getRoundedComponent(int component) {
		component /= 100;

		component = (int) component;

		component *= 100;

		return component;

	}

}
