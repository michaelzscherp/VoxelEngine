package world;

import models.RawModel;
import models.TexturedModel;
import normalMappingObjConverter.NormalMappedObjLoader;
import objConverter.ModelData;
import objConverter.OBJFileLoader;
import renderEngine.Loader;
import textures.ModelTexture;

public class ModelLoader {



	public static ModelData cubeData = OBJFileLoader.loadOBJ("cubeblock2");
	public static ModelData skyData = OBJFileLoader.loadOBJ("sky");

	public static RawModel cubeModel = Loader.loadToVAO(cubeData.getVertices(), cubeData.getTextureCoords(), cubeData.getNormals(), cubeData.getIndices());
	public static RawModel skyModel = Loader.loadToVAO(skyData.getVertices(), skyData.getTextureCoords(), skyData.getNormals(), skyData.getIndices());

	public static ModelTexture skyTex = new ModelTexture(Loader.loadTexture("sun2"));
	public static ModelTexture texture = new ModelTexture(Loader.loadTexture("rock"));

	public static TexturedModel sky = new TexturedModel(skyModel, skyTex);
	public static ModelTexture terrainTexture = new ModelTexture(texture.getID());
	
	
	// Stone for the blocks, so they stand out from the ground.
	public static ModelTexture blockTexture = new ModelTexture(Loader.loadTexture("186"));
	public static TexturedModel cube = new TexturedModel(NormalMappedObjLoader.loadOBJ("cubeblock2"), blockTexture);
	

	public static void initTextures() {
		
		texture.setNormalMap(Loader.loadTexture("rocknorm"));
		terrainTexture.setNormalMap(texture.getNormalMap());
		terrainTexture.setTerrain(true);
		blockTexture.setNormalMap(Loader.loadTexture("186norm2"));
		blockTexture.setReflectivity(0.2f);
		blockTexture.setShineDamper(10);
		
		
		texture.setReflectivity(0.2f);

		texture.setShineDamper(10);

	}




}
