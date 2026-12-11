package models;


public class RawModel {
	
	private int vaoID;
	private int vertexCount;
	
	
	
	// Dynamic models only: buffer IDs of positions, texture coordinates, normals, tangents.
	private int[] buffers;

	public RawModel(int vaoID, int vertexCount, int[] buffers) {
		this(vaoID, vertexCount);
		this.buffers = buffers;
	}

	public int[] getBuffers() {
		return buffers;
	}

	public RawModel(int vaoID, int vertexCount){
		this.vaoID = vaoID;
		this.vertexCount = vertexCount;
		
	}
	
	public int getVaoID() {
		return vaoID;
	}


	public int getVertexCount() {
		return vertexCount;
	}


}
