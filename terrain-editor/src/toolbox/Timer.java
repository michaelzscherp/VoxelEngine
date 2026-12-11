package toolbox;

import main.MainLoop;

public class Timer {

	private static long delay = 0;
	private static long time;

	public static void start() {
		Timer.time = System.currentTimeMillis();

	}

	public static void stop() {
		delay = System.currentTimeMillis() - Timer.time;
		if (delay == 0 | MainLoop.timeSinceLastFrame == 0) {
			System.out.println("The delay is 0 ms!!!");
		} else {
			System.out.println("----FPS-------");
			System.out.println("-- FPS: " + 1000 / delay + "(" + 1000 / (MainLoop.timeSinceLastFrame) + ")");
			System.out.println("-- Delay: " + delay + "ms (" + MainLoop.timeSinceLastFrame + ")");
			int percentage = Math.round( 100 / ((float) MainLoop.timeSinceLastFrame / ((float) delay)));
			System.out.println("-- DelayDelta: " + (MainLoop.timeSinceLastFrame - delay) + "(" + percentage + "%)");
			System.out.println("--------------");
		}

	}

}
