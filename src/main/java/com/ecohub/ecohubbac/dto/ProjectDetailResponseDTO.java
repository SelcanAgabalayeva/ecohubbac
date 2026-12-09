
package com.ecohub.ecohubbac.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProjectDetailResponseDTO {

    private Long id;
    private String categoryAz;
    private String categoryEn;
    private String titleAz;
    private String titleEn;
    private String subtitleAz;
    private String subtitleEn;
    private String image;
    private String descriptionAz;
    private String descriptionEn;
    private String missionAz;
    private String missionEn;
    private List<String> activitiesAz;
    private List<String> activitiesEn;
    private LocalDateTime createdAt;
}
