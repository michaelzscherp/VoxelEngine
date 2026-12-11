#version 400 core

in vec3 position;
in vec2 textureCoordinates;
in vec3 normal;
in vec3 tangent;


out vec2 pass_textureCoordinates;
out vec3 TBN1;
out vec3 TBN2;
out vec3 TBN3;
out vec3 worldPosition;


uniform mat4 transformationMatrix;
uniform mat4 projectionMatrix;
uniform mat4 viewMatrix;




void main(void){


	
	worldPosition = (transformationMatrix * vec4(position,1.0)).xyz;
	vec4 positionRelativeToCam = viewMatrix * transformationMatrix * vec4(position,1.0);
	
	gl_Position = projectionMatrix * positionRelativeToCam;

	pass_textureCoordinates = textureCoordinates;
	
	vec3 norm = normalize((transformationMatrix * vec4(normal,0.0)).xyz);
	vec3 tang = normalize((transformationMatrix * vec4(tangent,0.0)).xyz);
	vec3 bitang = normalize(cross(norm,tang));
	

	TBN1 = vec3(tang.x, bitang.x, norm.x);
	TBN2 = vec3(tang.y, bitang.y, norm.y);
	TBN3 = vec3(tang.z, bitang.z, norm.z);
	
	
	
	
	
}