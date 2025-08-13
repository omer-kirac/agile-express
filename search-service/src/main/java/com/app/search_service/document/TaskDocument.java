package com.app.search_service.document;

import com.app.search_service.model.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Data
@Document(indexName = "tasks")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TaskDocument {
    @Id
    private Long taskId;

    @Field(type = FieldType.Text, analyzer = "standard")
    private String title;

    @Field(type = FieldType.Text, analyzer = "standard")
    private String description;

    @Field(type = FieldType.Long)
    private Long assigneeId;

    @Field(type = FieldType.Text, analyzer = "standard")
    private String assigneeName;

    @Field(type = FieldType.Keyword)
    private TaskStatus status;

    @Field(type = FieldType.Long)
    private Long storyPoints;

    @Field(type = FieldType.Long)
    private Long projectId;

    @Field(type = FieldType.Long)
    private Long sprintId;
} 