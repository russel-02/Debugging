package com.svi.objects;

import java.util.List;
import java.util.Map;

public class DataObjects {
	Map<String, String> lookupDataMap;
	List<Map<String, String>> coaMap;
	
	public DataObjects() {
		super();
		// TODO Auto-generated constructor stub
	}
	
	public DataObjects(Map<String, String> lookupDataMap, List<Map<String, String>> coaMap) {
		super();
		this.lookupDataMap = lookupDataMap;
		this.coaMap = coaMap;
	}

	public Map<String, String> getLookupDataMap() {
		return lookupDataMap;
	}

	public void setLookupDataMap(Map<String, String> lookupDataMap) {
		this.lookupDataMap = lookupDataMap;
	}

	public List<Map<String, String>> getCoaMap() {
		return coaMap;
	}

	public void setCoaMap(List<Map<String, String>> coaMap) {
		this.coaMap = coaMap;
	}

	@Override
	public String toString() {
		return "DataObjects [lookupDataMap=" + lookupDataMap + ", coaMap=" + coaMap + "]";
	}
	
}
