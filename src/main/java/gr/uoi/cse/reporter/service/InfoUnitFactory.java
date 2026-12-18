package gr.uoi.cse.reporter.service;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;

import javax.imageio.ImageIO;

import gr.uoi.cse.reporter.model.ImageInfoUnit;
import gr.uoi.cse.reporter.model.InfoUnit;
import gr.uoi.cse.reporter.model.TableInfoUnit;
import gr.uoi.cse.reporter.model.TextInfoUnit;
import gr.uoi.cse.reporter.model.TitleInfoUnit;

public class InfoUnitFactory {

	public InfoUnit createTitle(String title, List<String> tags) {
		if (title == null || title.isBlank()) {
			throw new IllegalArgumentException("Title cannot be empty.");
		}
		return new TitleInfoUnit(title.trim(), tags);
	}

	public InfoUnit createText(String title, List<String> tags, String text) {
		if (title == null || title.isBlank() || text == null || text.isBlank()) {
			throw new IllegalArgumentException("Title or text cannot be empty.");
		}
		return new TextInfoUnit(title.trim(), tags, text);
	}

	public InfoUnit createImage(String title, List<String> tags, String imagePath, String caption) {
		if (title == null || title.isBlank() || imagePath == null || imagePath.isBlank()) {
			throw new IllegalArgumentException("Invalid image data.");
		}

		String cleanPath = imagePath.trim();//bgazw keno

		// tsekaroume an yparxei to arxeio ston disko, den einai adeio kai exei swsth katalhksh
		File img = new File(cleanPath);
		String lower = cleanPath.toLowerCase();
		boolean hasImageExt = lower.endsWith(".png") || lower.endsWith(".jpg")
				|| lower.endsWith(".jpeg") || lower.endsWith(".gif") || lower.endsWith(".bmp");

		if (!img.exists() || !img.isFile() || img.length() == 0 || !hasImageExt) {
			throw new IllegalArgumentException("Image file does not exist or is invalid.");
		}

		// dokimazoume na diavasoume thn eikona gia na piasoume katestrammena arxeia .png
		try {
			BufferedImage decoded = ImageIO.read(img);
			if (decoded == null) {
				throw new IllegalArgumentException("File content is not a valid image.");
			}
		} catch (IOException e) {
			throw new IllegalArgumentException("Could not read image file.");
		}

		return new ImageInfoUnit(title.trim(), tags, cleanPath, caption);
	}

	public InfoUnit createTable(String title, List<String> tags, String[][] tableData) {
		if (title == null || title.isBlank() || tableData == null
				|| tableData.length == 0 || tableData[0] == null || tableData[0].length == 0) {
			throw new IllegalArgumentException("Invalid table data.");
		}

		// elegxos na mhn exei kenh sthlh stis epikefalides
		for (int i = 0; i < tableData[0].length; i++) {
			if (tableData[0][i] == null || tableData[0][i].isBlank()) {
				throw new IllegalArgumentException("Table header cannot be empty.");
			}
		}
			return new TableInfoUnit(title.trim(), tags, tableData);
	}
}
