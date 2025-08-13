package com.app.search_service.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Data
@Document(indexName = "projects")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProjectDocument {
    @Id
    private Long projectId;

    @Field(type = FieldType.Text, analyzer = "standard")
    private String projectName;
} 