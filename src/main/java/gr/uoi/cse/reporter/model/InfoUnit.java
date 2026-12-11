package gr.uoi.cse.reporter.model;


import java.time.LocalDateTime; //
import java.util.ArrayList; //
import java.util.Collection; //
import java.util.Collections; //
import java.util.List; //
import java.util.Objects; //
import java.util.UUID; // kathe InfoUnit pairnei aytomata ena monadiko id 


public abstract class InfoUnit {
	private final String id;
	private final String title;
	private final LocalDateTime creationDate;
	private final List<String> tags;

	public InfoUnit(String id, String title, List<String> tags) {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("InfoUnit id must not be null or blank.");
		}
		if (title == null || title.isBlank()) {
			throw new IllegalArgumentException("InfoUnit title must not be null or blank.");
		}
		this.id = id;
		this.title = title;
		this.creationDate = LocalDateTime.now();
		this.tags = sanitizeTags(tags);
	}
	public InfoUnit(String title, List<String> tags) {
		this(UUID.randomUUID().toString(),title, tags);
	}
	public String getId() {
		return id;
	}
	public String getTitle() {
		return title;
	}
	public LocalDateTime getCreationDate() {
		return creationDate;
	}
	public List<String> getTags(){
		return tags;
	}
	public boolean hasTag(String tag) {
		if (tag == null || tag.isBlank()) {
			return false;
		}
		String target = tag.trim();
		for (String existingTag : tags) {
			if (existingTag.equalsIgnoreCase(target)) {
				return true;
			}
		}
		return false;
	}
	
	public boolean hasAnyTag(Collection<String> requestedTags) {
		if (requestedTags == null || requestedTags.isEmpty()) {
			return false;
		}
		for (String requestedTag : requestedTags) {
			if (hasTag(requestedTag)) {
				return true;
			}
		}
		return false;
	}
	
	
	
	public abstract InfoUnitType getType();
	public String getDescription() {
		return "[" + getType() + "]" + title;
	}
	
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (!(obj instanceof InfoUnit)) { //Elenxei an to antikeimeno obj pou dinetai gia sygkrish einai ontws infoUnit
			return false;
		}
		InfoUnit other = (InfoUnit) obj;
		return Objects.equals(id, other.id);
	}
		public int hashCode() {
			return Objects.hash(id);
		}
	
	private List<String> sanitizeTags(List<String> inputTags) {
		List<String> cleaned = new ArrayList<>();
		if (inputTags == null) {
			return Collections.emptyList();
		}
		for (String tag : inputTags) {
			if (tag != null && !tag.isBlank()) {
				String trimmed = tag.trim();
				if (!containsIgnoreCase(cleaned, trimmed)) {
					cleaned.add(trimmed);
				}
			}
		}
		return Collections.unmodifiableList(cleaned);
	}
	
	private boolean containsIgnoreCase(List<String> values, String candidate ) {
		for (String value : values) {
			if (value.equalsIgnoreCase(candidate)) {
				return true;
			}
		}
		return false;
	}
}