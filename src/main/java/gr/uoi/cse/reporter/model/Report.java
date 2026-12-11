package gr.uoi.cse.reporter.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;


public class Report {
	
	private String id;
	private String name;
	private List<InfoUnit> infoUnits;

	public Report(String id, String name) {
		this(id, name, Collections.emptyList());
	}

	public Report(String name) {
		this(UUID.randomUUID().toString(), name , Collections.emptyList());
	}


	private Report(String id, String name, List<InfoUnit> infoUnits) {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("Report id cannot be blank");
		}
		if (name == null || name.isBlank()) {
			throw new IllegalArgumentException("Report name cannot be blank.");
		}
	
		this.id = id;
		this.name = name;
		this.infoUnits = new ArrayList<>();
		if (infoUnits != null) {
			for (InfoUnit unit : infoUnits) {
				if (unit == null) {
					throw new IllegalArgumentException("InfoUnite cannot be blank");
				}
				this.infoUnits.add(unit);
			}
		}
	}

	public String getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public List<InfoUnit> getInfoUnits() {
		return Collections.unmodifiableList(new ArrayList<>(infoUnits));
	}
	
	public int getInfoUnitCount() {
		return infoUnits.size();
	}


	public void addInfoUnit(InfoUnit infoUnit) {
		if (infoUnit == null ) {
			throw new IllegalArgumentException("InfoUnit cannot be blank");
		}
	
		if (containsInfoUnit(infoUnit.getId())) {
			throw new IllegalArgumentException("Duplicate InfoUnit id in reports: " + infoUnit.getId());
		}
		infoUnits.add(infoUnit);
	}

	public boolean removeInfoUnit(String infoUnitId) {
		if (infoUnitId == null || infoUnitId.isBlank()) {
			return false;
		} 
		for (int i = 0; i< infoUnits.size(); i++) {
			if (infoUnits.get(i).getId().equals(infoUnitId)) {
				infoUnits.remove(i);
				return true;
			}
		}
		return false;
	}
	
	public Optional<InfoUnit> findInfoUnitById(String infoUnitId) {
		if (infoUnitId == null || infoUnitId.isBlank()) {
			return Optional.empty();
		}
		for (InfoUnit unit : infoUnits) {
			if (unit.getId().equals(infoUnitId)) {
				return Optional.of(unit);
			}
		}
		return Optional.empty();
	}
	
	public boolean removeInfoUnit(InfoUnit infoUnit) {
		if (infoUnit == null) {
			return false;
		}
		return removeInfoUnit(infoUnit.getId());
	}

	public boolean containsInfoUnit(String infoUnitId) {
		return findInfoUnitById(infoUnitId).isPresent();
	}
	
	public Report filterByTags(Collection<String> filterTags) {
		List<InfoUnit> matchedUnits = new ArrayList<>();
		
		for (InfoUnit unit : infoUnits) {
			if (unit.hasAnyTag(filterTags)) {
				matchedUnits.add(unit);
			}
		}
	
		return new Report(UUID.randomUUID().toString(), name, matchedUnits);
	}

	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (!(obj instanceof Report)) {
			return false;
		}
		Report other = (Report) obj;
		return Objects.equals(id, other.id);
	}

	public int hashCode() {
		return Objects.hash(id);
	}
}
