package world;

import models.RawModel;
import models.TexturedModel;
import objConverter.ModelData;
import objConverter.OBJFileLoader;
import renderEngine.Loader;
import textures.ModelTexture;

public class ModelLoader {

	public static Loader loader = new Loader();
	public static ModelData cubeData = OBJFileLoader.loadOBJ("cubeblock2");
	public static ModelData cubeData2 = OBJFileLoader.loadOBJ("eCube");

	public static RawModel cubeModel = loader.loadToVAO(cubeData.getVertices(), cubeData.getTextureCoords(), cubeData.getNormals(), cubeData.getIndices());
	public static RawModel cubeModel2 = loader.loadToVAO(cubeData2.getVertices(), cubeData2.getTextureCoords(), cubeData2.getNormals(), cubeData2.getIndices());

	public static ModelTexture grass = new ModelTexture(loader.loadTexture("blockAtlas"));
	public static ModelTexture earth = new ModelTexture(loader.loadTexture("dirt"));

	public static TexturedModel grassCube = new TexturedModel(cubeModel, grass);
	public static TexturedModel earthCube = new TexturedModel(cubeModel2, earth);
	
	
	public static void setAttributes(){
		grass.setShineDamper(100);
		grass.setReflectivity(0.05f);

	}
	
	
	public static void cleanUp(){
		loader.cleanUp();
	}

}
