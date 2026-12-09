
package com.ecohub.ecohubbac.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProjectResponseDTO {

    private Long id;
    private String categoryAz;
    private String categoryEn;
    private String titleAz;
    private String titleEn;
    private String descriptionAz;
    private String descriptionEn;
    private String image;
    private LocalDateTime createdAt;
}
