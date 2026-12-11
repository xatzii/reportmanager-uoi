package gr.uoi.cse.reporter.model;

import java.util.List;

public class ImageInfoUnit extends InfoUnit {
	private String imagePath;
	private String caption;
	
	public ImageInfoUnit(String id, String title, List<String> tags, String imagePath, String caption) {
		super(id, title, tags);
		if (imagePath == null || image.Path.isBlank()) { 
			throw new IllegalArgumentException("Image cannot be blank.");
		}
		this.imagePath = imagePath;
		if (caption == null) {
			this.caption = "";
		}
		else {
			this.caption = caption;
		}
	}

	public public ImageInfoUnit(String id, String title, List<String> tags, String imagePath, String caption) {
		super(title,tags);
		if (imagePath == null || imagePath.isBlank()) {
			throw new IllegalArgumentException("Image path cannot be blank.");
		}
		this.imagePath = imagePath;
		if (caption == null) {
			this.caption = "";
		}
		else {
			this.caption = caption;
		}
	}
	public String getImagePath() {
		return imagePath;
	}
	public String getCaption() {
		return caption;
	}
	public InfoUnitType getType() {
		return InfoUnitType.IMAGE;
	}
}
