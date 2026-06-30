package com.disaster.service;

import com.disaster.dto.DisasterDTO;
import com.disaster.model.Disaster;
import java.util.List;

public interface DisasterService {

    Disaster saveDisaster(Disaster disaster);

    List<Disaster> getAllDisasters();

    List<Disaster> getDisastersByStatus(String status);

    List<Disaster> getDisastersBySeverity(String severity);

    Disaster getDisasterById(Long id);

	void save(Disaster disaster);
	
	long getTotalDisasterCount();
	
	long getHighDisasterCount();
	long getMediumDisasterCount();
	long getLowDisasterCount();

	long getHighSeverityCount();

	long getLowSeverityCount();

	void deleteDisasterById(Long id);
	List<Disaster> getAllDisastersLatestFirst();
	List<DisasterDTO> getDisastersForMap();

	List<Disaster> searchByIdOrLocation(String keyword);

	void updateStatus(Long id, String status);

}
