package renderEngine;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.List;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.EXTTextureFilterAnisotropic;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;
import org.newdawn.slick.opengl.Texture;
import org.newdawn.slick.opengl.TextureLoader;

import models.RawModel;

public class Loader {
	private static List<Integer> vaos = new ArrayList<Integer>();
	private static List<Integer> vbos = new ArrayList<Integer>();
	private static List<Integer> textures = new ArrayList<Integer>();

	public static RawModel loadToVAO(float[] positions, float[] textureCoords, float[] normals, int[] indicies) {
		int vaoID = createVAO();
		bindIndiciesBuffer(indicies);
		storeDataInAttributeList(0, 3, positions);
		storeDataInAttributeList(1, 2, textureCoords);
		storeDataInAttributeList(2, 3, normals);
		unbindVAO();
		return new RawModel(vaoID, indicies.length);
	}

	public static RawModel loadToVAO(float[] positions, float[] textureCoords, float[] normals, float[] tangents,
			int[] indicies) {
		int vaoID = createVAO();
		bindIndiciesBuffer(indicies);
		storeDataInAttributeList(0, 3, positions);
		storeDataInAttributeList(1, 2, textureCoords);
		storeDataInAttributeList(2, 3, normals);
		storeDataInAttributeList(3, 3, tangents);
		unbindVAO();
		return new RawModel(vaoID, indicies.length);
	}

	/**
	 * Like loadToVAO with tangents, but positions, normals and tangents go into dynamic buffers
	 * that updateBuffer can overwrite in place (for the editable terrain).
	 */
	public static RawModel loadDynamicToVAO(float[] positions, float[] textureCoords, float[] normals, float[] tangents,
			int[] indicies) {
		int vaoID = createVAO();
		bindIndiciesBuffer(indicies);
		int[] buffers = { storeDataInAttributeList(0, 3, positions, GL15.GL_DYNAMIC_DRAW),
				storeDataInAttributeList(1, 2, textureCoords, GL15.GL_STATIC_DRAW),
				storeDataInAttributeList(2, 3, normals, GL15.GL_DYNAMIC_DRAW),
				storeDataInAttributeList(3, 3, tangents, GL15.GL_DYNAMIC_DRAW) };
		unbindVAO();
		return new RawModel(vaoID, indicies.length, buffers);
	}

	/** Overwrites the contents of a buffer created by loadDynamicToVAO (same size). */
	public static void updateBuffer(int vboID, float[] data) {
		GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vboID);
		GL15.glBufferSubData(GL15.GL_ARRAY_BUFFER, 0, storeDataInFloatBuffer(data));
		GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
	}

	public static RawModel loadToVAO(float[] positions, int dimensions) {
		int vaoID = createVAO();
		storeDataInAttributeList(0, dimensions, positions);
		unbindVAO();
		return new RawModel(vaoID, positions.length / 2);
	}

	public static RawModel loadChunkToVAO(float[] positions, float[] random, float[] normals, int[] indicies) {
		int vaoID = createVAO();
		bindIndiciesBuffer(indicies);
		storeDataInAttributeList(0, 3, positions);
		storeDataInAttributeList(1, 1, random);
		storeDataInAttributeList(2, 3, normals);
		unbindVAO();
		return new RawModel(vaoID, indicies.length);
	}

	public static int loadTexture(String fileName) {
		Texture texture = null;
		try {
			texture = TextureLoader.getTexture("PNG", Class.class.getResourceAsStream("/res/" +fileName + ".png"));
			GL30.glGenerateMipmap(GL11.GL_TEXTURE_2D);
			// Trilinear filtering without LOD bias: a negative bias samples finer mip levels than the
			// screen can resolve, which makes tiled textures and normal maps shimmer in motion.
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR_MIPMAP_LINEAR);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL14.GL_TEXTURE_LOD_BIAS, 0);
			if (GLContext.getCapabilities().GL_EXT_texture_filter_anisotropic) {
				float amount = Math.min(16f,
						GL11.glGetFloat(EXTTextureFilterAnisotropic.GL_MAX_TEXTURE_MAX_ANISOTROPY_EXT));
				GL11.glTexParameterf(GL11.GL_TEXTURE_2D, EXTTextureFilterAnisotropic.GL_TEXTURE_MAX_ANISOTROPY_EXT,
						amount);
				System.out.println("Anisotropic Filtering is supported!");
			} else {
				System.out.println("Anisotropic Filtering is not supported!");
			}
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		int textureID = texture.getTextureID();
		textures.add(textureID);

		return textureID;

	}

	public static void cleanUp() {
		for (int vao : vaos) {
			GL30.glDeleteVertexArrays(vao);
		}
		for (int vbo : vbos) {
			GL15.glDeleteBuffers(vbo);
		}
		for (int texture : textures) {
			GL11.glDeleteTextures(texture);
		}
	}

	private static int createVAO() {
		int vaoID = GL30.glGenVertexArrays();
		vaos.add(vaoID);
		GL30.glBindVertexArray(vaoID);
		return vaoID;
	}

	private static void storeDataInAttributeList(int attributeNumber, int coordinateSize, float[] data) {
		storeDataInAttributeList(attributeNumber, coordinateSize, data, GL15.GL_STATIC_DRAW);
	}

	private static int storeDataInAttributeList(int attributeNumber, int coordinateSize, float[] data, int usage) {
		int vboID = GL15.glGenBuffers();
		vbos.add(vboID);
		GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vboID);
		FloatBuffer buffer = storeDataInFloatBuffer(data);
		GL15.glBufferData(GL15.GL_ARRAY_BUFFER, buffer, usage);
		GL20.glVertexAttribPointer(attributeNumber, coordinateSize, GL11.GL_FLOAT, false, 0, 0);
		GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
		return vboID;
	}

	private static void unbindVAO() {
		GL30.glBindVertexArray(0);
	}

	private static void bindIndiciesBuffer(int[] indicies) {
		int vboID = GL15.glGenBuffers();
		vbos.add(vboID);
		GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, vboID);
		IntBuffer buffer = storeDataInIntBuffer(indicies);
		GL15.glBufferData(GL15.GL_ELEMENT_ARRAY_BUFFER, buffer, GL15.GL_STATIC_DRAW);
	}

	private static IntBuffer storeDataInIntBuffer(int[] data) {
		IntBuffer buffer = BufferUtils.createIntBuffer(data.length);
		buffer.put(data);
		buffer.flip();
		return buffer;
	}

	private static FloatBuffer storeDataInFloatBuffer(float[] data) {
		FloatBuffer buffer = BufferUtils.createFloatBuffer(data.length);
		buffer.put(data);
		buffer.flip();
		return buffer;
	}
}
