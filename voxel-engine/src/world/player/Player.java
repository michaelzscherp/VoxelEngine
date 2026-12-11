package world.player;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.util.vector.Vector3f;

import models.RawModel;
import world.ModelLoader;

public class Player {

	private Vector3f rFoot, lFoot, rKnee, lKnee, lowerRBody, lowerLBody, upperRBody, upperLBody, head;// arm

	private final float lowerLegSize = 0.7f;
	private final float upperLegSize = 0.35f;
	private final float lowerBodyWidth = 0.2f;

	private final float footWidth = 0.1f;
	private final float kneeWidth = 0.15f;

	private final int COUNT = 99 / 3;

	private float vertices[];
	private List<Float> verticesList = new ArrayList<Float>();
	private float normals[] = new float[COUNT * 3];
	private float textureCoords[] = new float[COUNT * 2];
	private int indicies[] = new int[COUNT];

	public Player() {
		rFoot = new Vector3f(-0.5f, -1, 0);
		rKnee = new Vector3f(-0.5f, -1 + lowerLegSize, 0);

		// default pose
		createPlayer();
	}

	public RawModel updatePlayer() {
		// change position
		createPlayer();
		return ModelLoader.loader.loadToVAO(vertices, textureCoords, normals, indicies);
	}

	private void createPlayer() {

		
		//bottomFoot
		verticesList.add(rFoot.x + footWidth);
		verticesList.add(rFoot.y - footWidth);
		verticesList.add(rFoot.z - footWidth);

		verticesList.add(rFoot.x - footWidth);
		verticesList.add(rFoot.y - footWidth);
		verticesList.add(rFoot.z + footWidth);

		verticesList.add(rFoot.x + footWidth);
		verticesList.add(rFoot.y - footWidth);
		verticesList.add(rFoot.z + footWidth);

		verticesList.add(rFoot.x - footWidth);
		verticesList.add(rFoot.y - footWidth);
		verticesList.add(rFoot.z - footWidth);

		verticesList.add(rFoot.x - footWidth);
		verticesList.add(rFoot.y - footWidth);
		verticesList.add(rFoot.z + footWidth);

		verticesList.add(rFoot.x + footWidth);
		verticesList.add(rFoot.y - footWidth);
		verticesList.add(rFoot.z - footWidth);
		
		//side of lowerLeg

		verticesList.add(rFoot.x + footWidth);
		verticesList.add(rFoot.y - footWidth);
		verticesList.add(rFoot.z - footWidth);

		verticesList.add(rFoot.x - footWidth);
		verticesList.add(rFoot.y - footWidth);
		verticesList.add(rFoot.z - footWidth);

		verticesList.add(rKnee.x + kneeWidth);
		verticesList.add(rKnee.y);
		verticesList.add(rKnee.z - kneeWidth);

		verticesList.add(rKnee.x + kneeWidth);
		verticesList.add(rKnee.y);
		verticesList.add(rKnee.z - kneeWidth);

		verticesList.add(rKnee.x - kneeWidth);
		verticesList.add(rKnee.y);
		verticesList.add(rKnee.z - kneeWidth);

		verticesList.add(rFoot.x - footWidth);
		verticesList.add(rFoot.y - footWidth);
		verticesList.add(rFoot.z - footWidth);

		verticesList.add(rFoot.x + footWidth);
		verticesList.add(rFoot.y - footWidth);
		verticesList.add(rFoot.z - footWidth);

		verticesList.add(rFoot.x + footWidth);
		verticesList.add(rFoot.y - footWidth);
		verticesList.add(rFoot.z + footWidth);

		verticesList.add(rKnee.x + kneeWidth);
		verticesList.add(rKnee.y);
		verticesList.add(rKnee.z + kneeWidth);

		verticesList.add(rKnee.x + kneeWidth);
		verticesList.add(rKnee.y);
		verticesList.add(rKnee.z - kneeWidth);

		verticesList.add(rKnee.x + kneeWidth);
		verticesList.add(rKnee.y);
		verticesList.add(rKnee.z + kneeWidth);

		verticesList.add(rFoot.x + footWidth);
		verticesList.add(rFoot.y - footWidth);
		verticesList.add(rFoot.z - footWidth);

		verticesList.add(rFoot.x - footWidth);
		verticesList.add(rFoot.y - footWidth);
		verticesList.add(rFoot.z + footWidth);

		verticesList.add(rFoot.x + footWidth);
		verticesList.add(rFoot.y - footWidth);
		verticesList.add(rFoot.z + footWidth);

		verticesList.add(rKnee.x + kneeWidth);
		verticesList.add(rKnee.y);
		verticesList.add(rKnee.z + kneeWidth);

		verticesList.add(rKnee.x + kneeWidth);
		verticesList.add(rKnee.y);
		verticesList.add(rKnee.z + kneeWidth);

		verticesList.add(rKnee.x - kneeWidth);
		verticesList.add(rKnee.y);
		verticesList.add(rKnee.z + kneeWidth);

		verticesList.add(rFoot.x - footWidth);
		verticesList.add(rFoot.y - footWidth);
		verticesList.add(rFoot.z + footWidth);

		verticesList.add(rFoot.x - footWidth);
		verticesList.add(rFoot.y - footWidth);
		verticesList.add(rFoot.z + footWidth);

		verticesList.add(rFoot.x - footWidth);
		verticesList.add(rFoot.y - footWidth);
		verticesList.add(rFoot.z - footWidth);

		verticesList.add(rKnee.x - kneeWidth);
		verticesList.add(rKnee.y);
		verticesList.add(rKnee.z + kneeWidth);

		verticesList.add(rKnee.x - kneeWidth);
		verticesList.add(rKnee.y);
		verticesList.add(rKnee.z - kneeWidth);

		verticesList.add(rKnee.x - kneeWidth);
		verticesList.add(rKnee.y);
		verticesList.add(rKnee.z + kneeWidth);

		verticesList.add(rFoot.x - footWidth);
		verticesList.add(rFoot.y - footWidth);
		verticesList.add(rFoot.z - footWidth);
		
		
		//side of upper leg
		
		
		

		vertices = new float[verticesList.size()];

		int i2 = 0;
		for (float v : verticesList) {
			vertices[i2] = v;
			i2++;
		}

		for (int i = 0; i < COUNT / 3; i++) {
			textureCoords[i + 0] = 0;
			textureCoords[i + 1] = 1;

			textureCoords[i + 2] = 1;
			textureCoords[i + 3] = 0;

			textureCoords[i + 4] = 0;
			textureCoords[i + 5] = 0;
		}

		for (int i = 0; i < COUNT * 3; i++) {
			normals[i] = -1;
		}

		for (int i = 0; i < COUNT; i++) {
			indicies[i] = i;
		}

	}

}
