#version 400 core

in vec2 pass_textureCoordinates;
in vec3 TBN1;
in vec3 TBN2;
in vec3 TBN3;

in vec3 worldPosition;

layout(location = 0) out vec4 out_Color;
layout(location = 1) out vec4 out_Normal;
layout(location = 2) out vec4 out_Position;


uniform sampler2D modelTexture;
uniform sampler2D normalMap;
uniform float ID;
// 1 for the editable terrain: coloured by height and slope.
uniform float terrain;

const float near = 1;
const float far = 2000;


void main(void){
	
	
	vec3 unitNormal = normalize((2.0 *  texture(normalMap, pass_textureCoordinates) - 1.0).xyz);
	
	vec4 textureColour = texture(modelTexture, pass_textureCoordinates);
	

	float z = gl_FragCoord.z * 2.0 - 1.0 ; 
	
	float linearDepth = 1- ((2.0 * near * far) / (far + near - z * (far - near))/far);	
	
	
	

 	mat3 toTangentSpace = mat3(
		TBN1.x, TBN1.y, TBN1.z,
		TBN2.x, TBN2.y, TBN2.z,
		TBN3.x, TBN3.y, TBN3.z
	);



	vec3 normal = normalize(transpose(toTangentSpace) * unitNormal);

	vec3 albedo = textureColour.rgb;
	if (terrain > 0.5) {
		// The texture only adds detail; the material follows height and slope.
		vec3 surfaceNormal = normalize(vec3(TBN1.z, TBN2.z, TBN3.z));
		float detail = dot(albedo, vec3(0.299, 0.587, 0.114));
		float steepness = 1.0 - surfaceNormal.y; // 0 flat, about 0.3 at 45 degrees
		float height = worldPosition.y + detail * 40.0; // break up the transitions

		vec3 grass = vec3(0.30, 0.42, 0.16) * (0.55 + detail);
		vec3 rock = vec3(0.47, 0.43, 0.40) * (0.45 + detail);
		vec3 snow = vec3(0.92, 0.94, 0.98) * (0.9 + 0.2 * detail);

		// Grass on low, gentle ground, rock elsewhere, snow above the snow line where it can lie.
		float grassAmount = (1.0 - smoothstep(0.10, 0.25, steepness)) * (1.0 - smoothstep(60.0, 140.0, height));
		float snowAmount = smoothstep(160.0, 200.0, height) * (1.0 - smoothstep(0.35, 0.6, steepness));
		albedo = mix(mix(rock, grass, grassAmount), snow, snowAmount);

		// Snow is smooth: fade out the rock normal map.
		normal = normalize(mix(normal, surfaceNormal, 0.8 * snowAmount));
	}

	out_Position = vec4(1000000,1000000,10000000,ID);

	 
	out_Position =  vec4(worldPosition,ID );
	
	out_Color = vec4(albedo, linearDepth);
	
	out_Normal = vec4((normal + 1) /2, 1);
	
}