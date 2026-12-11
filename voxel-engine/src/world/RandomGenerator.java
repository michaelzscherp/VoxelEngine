package world;

import java.util.Random;

public class RandomGenerator {

	private final float amplitude = 150;
	private final float roughness = 3f;
	private final int layers = 1;
	private final float stretchFactor = 300;
	private Random random = new Random();
	private int seed;
	
	public RandomGenerator (){
		seed = random.nextInt(2147483647);
	}

	public RandomGenerator(int seed) {
		this.seed = seed;
	}

	public float getHeight(float x, float z) {
		float total = getInterpolatedNoise(x / stretchFactor, z / stretchFactor) * amplitude;
		
		total += 40;
		
		return  total;

	}

	private float getInterpolatedNoise(float x, float z) {
		int intX = (int) x;
		int intZ = (int) z;
		
		if(x<=-1){
			intX +=1;
			
		}
		if(z<=-1){
			intZ +=1;
			
		}
		
		float fracX = x - intX;
		float fracZ = z - intZ;

		float v1 = getSmoothHeight(intX, intZ);
		float v2 = getSmoothHeight(intX + 1, intZ);
		float v3 = getSmoothHeight(intX, intZ + 1);
		float v4 = getSmoothHeight(intX + 1, intZ + 1);

		float i1 = interpolate(v1, v2, fracX);
		float i2 = interpolate(v3, v4, fracX);
		return interpolate(i1, i2, fracZ);

	}

	private float interpolate(float a, float b, float blend) {
		double theta = blend * Math.PI;
		float f = (float) (1f - Math.cos(theta)) * 0.5f;
		return a * (1f - f) + b * f;
	}

	private float getSmoothHeight(float x, float z) {
		float corners = (generateNoise(x - 1, z - 1) + generateNoise(x - 1, z + 1) + generateNoise(x + 1, z - 1) + generateNoise(x + 1, z + 1)) / 16f;
		float sides = (generateNoise(x, z - 1) + generateNoise(x - 1, z) + generateNoise(x + 1, z) + generateNoise(x, z + 1)) / 8f;
		float center = generateNoise(x, z) / 4f;

		return center + sides + corners;
	}

	private float generateNoise(float x, float z) {

		random.setSeed((long) (x * 49632 + z * 325176 + seed));

		return random.nextFloat() * 2f - 1f;

	}

}
