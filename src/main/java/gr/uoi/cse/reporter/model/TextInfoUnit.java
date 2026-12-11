package gr.uoi.cse.reporter.model;

public class TextInfoUnit extends InfoUnit {
	private String text;
	
	public TextInfoUnit(String id, String title,  List<String> tags, String text) {
		super (id, title, tags);
		if (text == null || text.isBlank()) {
			throw new IllegalArgumentException("Text content cannto be blank.");
		}
		this.text = text;
	}

	public TextInfoUnit(String title, List<String> tags, String text) { //Ama den exei id hdh h klash infoUnit paragei monh ths ena automato id
		super(title, tags);
		if (text == null || text.isBlank()) {
			throw new IllegalArgumentException("Text content cannot be blank.");
		}
		this.text = text;
	}
	public String getText() {
		return text;
	}
	public InfoUnitTypr getType() {
		return InfoUnitType.TEXT;
	}
}
