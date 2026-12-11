package toolbox;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.imageio.ImageIO;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

/** Saves the current back buffer as a PNG in screenshots/. Call after rendering, before Display.update(). */
public class Screenshot {

	public static void save() {
		File dir = new File("screenshots");
		dir.mkdirs();
		save(new File(dir, "terrain_editor_" + new SimpleDateFormat("yyyyMMdd_HHmmss_SSS").format(new Date()) + ".png"));
	}

	public static void save(File file) {
		int width = Display.getWidth();
		int height = Display.getHeight();

		// Read from the window's back buffer, even if an offscreen FBO is still bound; restore it afterwards.
		int previousReadFbo = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
		GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, 0);
		ByteBuffer pixels = BufferUtils.createByteBuffer(width * height * 4);
		GL11.glReadBuffer(GL11.GL_BACK);
		GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
		GL11.glReadPixels(0, 0, width, height, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, pixels);
		GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, previousReadFbo);

		BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				int i = (x + y * width) * 4;
				int r = pixels.get(i) & 0xFF;
				int g = pixels.get(i + 1) & 0xFF;
				int b = pixels.get(i + 2) & 0xFF;
				// OpenGL's origin is bottom-left, images are top-left: flip vertically.
				image.setRGB(x, height - 1 - y, (r << 16) | (g << 8) | b);
			}
		}

		try {
			ImageIO.write(image, "PNG", file);
			System.err.println("Screenshot saved: " + file.getPath());
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
