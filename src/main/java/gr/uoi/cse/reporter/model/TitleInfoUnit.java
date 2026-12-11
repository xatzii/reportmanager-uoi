package gr.uoi.cse.reporter.model;
import java.util.List;

public class TitleInfoUnit extends InfoUnit {
	public TitleInfoUnit(String id, String title, List<String> tags) {
		super(id, title, tags);
	}

	public TitleInfoUnit(String title, List<String> tags) {
		super(title, tags);
	}

	public InfoUnitType getType() {
		return InfoUnitType.TITLE;
	}
}
