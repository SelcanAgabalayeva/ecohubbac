
package com.ecohub.ecohubbac.service.impl;

import com.ecohub.ecohubbac.dto.ProjectDetailResponseDTO;
import com.ecohub.ecohubbac.dto.ProjectResponseDTO;
import com.ecohub.ecohubbac.entity.Category;
import com.ecohub.ecohubbac.entity.Project;
import com.ecohub.ecohubbac.repository.CategoryRepository;
import com.ecohub.ecohubbac.repository.ProjectRepository;
import com.ecohub.ecohubbac.service.FileService;
import com.ecohub.ecohubbac.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final CategoryRepository categoryRepository;
    private final FileService fileService;

    // Ən yeni yaradılan layihə əvvəl göstərilir.
    // Mövcud layihələrin created_at tarixlərinə toxunulmur.
    @Override
    public List<ProjectResponseDTO> getProjectsByCategory(String categoryName) {

        List<Project> projects = projectRepository.findAll(
                Sort.by(Sort.Order.desc("createdAt").nullsLast())
        );

        if (categoryName != null &&
                !categoryName.isBlank() &&
                !categoryName.equalsIgnoreCase("Hamısı") &&
                !categoryName.equalsIgnoreCase("All")) {

            projects = projects.stream()
                    .filter(project -> project.getCategory() != null &&
                            (
                                    project.getCategory().getName()
                                            .equalsIgnoreCase(categoryName)
                                            ||
                                            (project.getCategory().getNameEn() != null &&
                                                    project.getCategory().getNameEn()
                                                            .equalsIgnoreCase(categoryName))
                            ))
                    .collect(Collectors.toList());
        }

        return projects.stream()
                .map(this::toProjectResponseDTO)
                .collect(Collectors.toList());
    }

    // Layihənin ətraflı məlumatlarını gətirir
    @Override
    public ProjectDetailResponseDTO getProjectById(Long id) {

        Project project = projectRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Layihə tapılmadı: " + id));

        return new ProjectDetailResponseDTO(
                project.getId(),
                project.getCategory() != null
                        ? project.getCategory().getName() : "",
                project.getCategory() != null
                        ? project.getCategory().getNameEn() : "",
                project.getTitle(),
                project.getTitleEn(),
                project.getSubtitle(),
                project.getSubtitleEn(),
                project.getImageUrl(),
                project.getDescription(),
                project.getDescriptionEn(),
                project.getMission(),
                project.getMissionEn(),
                project.getActivities(),
                project.getActivitiesEn(),
                project.getCreatedAt()
        );
    }

    // Kateqoriyaları gətirir
    @Override
    public List<String> getAllCategories() {

        List<Category> categories = categoryRepository.findAll(
                Sort.by(Sort.Direction.ASC, "id")
        );

        List<String> categoryNames = categories.stream()
                .map(Category::getName)
                .collect(Collectors.toList());

        categoryNames.add(0, "Hamısı");

        return categoryNames;
    }

    // Yeni layihə yaradır
    @Override
    public Project createProject(Project project, MultipartFile file) {

        if (project.getCategory() != null &&
                project.getCategory().getId() != null) {

            Category category = categoryRepository
                    .findById(project.getCategory().getId())
                    .orElseThrow(() ->
                            new RuntimeException("Kateqoriya tapılmadı"));

            project.setCategory(category);
        }

        // Tarixi client-dən qəbul etmirik.
        // @PrePersist serverin cari tarixini yazacaq.
        project.setCreatedAt(null);

        if (file != null && !file.isEmpty()) {
            String imageUrl = fileService.uploadFile(file);
            project.setImageUrl(imageUrl);
        }

        return projectRepository.save(project);
    }

    // Layihəni yeniləyir
    @Override
    public Project updateProject(
            Long id,
            Project projectDetails,
            MultipartFile file
    ) {

        Project existingProject = projectRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Layihə tapılmadı: " + id));

        existingProject.setTitle(projectDetails.getTitle());
        existingProject.setTitleEn(projectDetails.getTitleEn());

        existingProject.setSubtitle(projectDetails.getSubtitle());
        existingProject.setSubtitleEn(projectDetails.getSubtitleEn());

        existingProject.setDescription(projectDetails.getDescription());
        existingProject.setDescriptionEn(projectDetails.getDescriptionEn());

        existingProject.setMission(projectDetails.getMission());
        existingProject.setMissionEn(projectDetails.getMissionEn());

        existingProject.setActivities(projectDetails.getActivities());
        existingProject.setActivitiesEn(projectDetails.getActivitiesEn());

        if (file != null && !file.isEmpty()) {
            String imageUrl = fileService.uploadFile(file);
            existingProject.setImageUrl(imageUrl);
        } else if (projectDetails.getImageUrl() != null) {
            existingProject.setImageUrl(projectDetails.getImageUrl());
        }

        if (projectDetails.getCategory() != null &&
                projectDetails.getCategory().getId() != null) {

            Category category = categoryRepository
                    .findById(projectDetails.getCategory().getId())
                    .orElseThrow(() ->
                            new RuntimeException("Kateqoriya tapılmadı"));

            existingProject.setCategory(category);
        }

        // createdAt dəyişdirilmir, ilkin tarix qorunur.
        return projectRepository.save(existingProject);
    }

    // Layihəni silir
    @Override
    public void deleteProject(Long id) {

        Project project = projectRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Layihə tapılmadı: " + id));

        projectRepository.delete(project);
    }

    // Bütün layihələri yaradılma tarixinə görə gətirir
    @Override
    public List<ProjectResponseDTO> getAllProjects() {

        List<Project> projects = projectRepository.findAll(
                Sort.by(Sort.Order.desc("createdAt").nullsLast())
        );

        return projects.stream()
                .map(this::toProjectResponseDTO)
                .collect(Collectors.toList());
    }

    // DTO mapping təkrarlanmasın deyə ayrıca metod
    private ProjectResponseDTO toProjectResponseDTO(Project project) {

        return new ProjectResponseDTO(
                project.getId(),
                project.getCategory() != null
                        ? project.getCategory().getName() : "",
                project.getCategory() != null
                        ? project.getCategory().getNameEn() : "",
                project.getTitle(),
                project.getTitleEn(),
                project.getDescription(),
                project.getDescriptionEn(),
                project.getImageUrl(),
                project.getCreatedAt()
        );
    }
}
