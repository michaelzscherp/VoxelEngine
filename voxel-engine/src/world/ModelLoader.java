package world;

import models.RawModel;
import models.TexturedModel;
import normalMappingObjConverter.NormalMappedObjLoader;
import objConverter.ModelData;
import objConverter.OBJFileLoader;
import renderEngine.Loader;
import textures.ModelTexture;

public class ModelLoader {

	public static Loader loader = new Loader();

	public static ModelData cubeData = OBJFileLoader.loadOBJ("cubeblock2");
	public static ModelData skyData = OBJFileLoader.loadOBJ("sky");

	public static RawModel cubeModel = loader.loadToVAO(cubeData.getVertices(), cubeData.getTextureCoords(), cubeData.getNormals(), cubeData.getIndices());
	public static RawModel skyModel = loader.loadToVAO(skyData.getVertices(), skyData.getTextureCoords(), skyData.getNormals(), skyData.getIndices());

	public static ModelTexture skyTex = new ModelTexture(loader.loadTexture("sun"));
	public static ModelTexture texture = new ModelTexture(loader.loadTexture("dust3"));
	public static ModelTexture cubeTexture = new ModelTexture(loader.loadTexture("186"));
	public static int groundTexture = texture.getID();

	public static TexturedModel sky = new TexturedModel(skyModel, skyTex);
	
	
	public static TexturedModel cube = new TexturedModel(NormalMappedObjLoader.loadOBJ("cubeblock2", loader), cubeTexture);
	

	public static void setAttributes() {
		cube.getTexture().setNormalMap(loader.loadTexture("186norm2"));
		cubeTexture.setReflectivity(0.2f);
		cubeTexture.setShineDamper(10);

	}


	public static void cleanUp() {
		loader.cleanUp();
	}

}
