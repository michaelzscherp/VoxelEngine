package world;

import main.MainLoop;

public class RandomGenerator {

	private final float amplitude = 100;
	private final float roughness = 4f;
	private final int layers = 3;
	private final float stretchFactor = 200;

	public int getHeight(float x, float z) {
		float total = getInterpolatedNoise(x / stretchFactor, z / stretchFactor) * amplitude;
		for (int i = 1; i < layers + 1; i++) {

			total += getInterpolatedNoise(x / (stretchFactor / (float) (Math.pow(roughness, i))), z / (stretchFactor / (float) (Math.pow(roughness, i)))) * amplitude / (i * 10);
		}

		return (int) total;

	}

	private float getInterpolatedNoise(float x, float z) {
		int intX = (int) x;
		int intZ = (int) z;
		float fracX = x - intX;
		float fracZ = z - intZ;

		float v1 = generateNoise(intX, intZ);
		float v2 = generateNoise(intX + 1, intZ);
		float v3 = generateNoise(intX, intZ + 1);
		float v4 = generateNoise(intX + 1, intZ + 1);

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

		MainLoop.random.setSeed((long) (x * 49632 + z * 325176 + MainLoop.seed));

		return MainLoop.random.nextFloat() * 2f - 1f;

	}

}
