package gr.uoi.cse.reporter.service;

import java.io.File;
import java.util.List;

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

		// tsekaroume an yparxei to arxeio eikonas ston disko
		File img = new File(imagePath);
		String lower = imagePath.toLowerCase();
		boolean isImage = lower.endsWith(".png") || lower.endsWith(".jpg")
				|| lower.endsWith(".jpeg") || lower.endsWith(".gif") || lower.endsWith(".bmp");

		if (!img.exists() || !img.isFile() || !isImage) {
			throw new IllegalArgumentException("Image file does not exist or is invalid.");
		}

		return new ImageInfoUnit(title.trim(), tags, imagePath, caption);
	}

	public InfoUnit createTable(String title, List<String> tags, String[][] tableData) {
		if (title == null || title.isBlank() || tableData == null) {
			throw new IllegalArgumentException("Invalid table data.");
		}
		return new TableInfoUnit(title.trim(), tags, tableData);
	}
}
