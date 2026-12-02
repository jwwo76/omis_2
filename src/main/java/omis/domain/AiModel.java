package omis.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "ai_models")
public class AiModel {
    @Id
    private UUID id = UUID.randomUUID();
    @Column(name = "name", nullable = false)
    private String name;
    @Convert(converter = Provider.JpaConverter.class) @Column(name = "provider", nullable = false)
    private Provider provider;
    @Column(name = "task_name", nullable = false)
    private String task;
    @Column(name = "description", length = 2000, nullable = false)
    private String description;

    protected AiModel() {}

    public AiModel(String name, Provider provider, String task, String description) {
        this.name = name;
        this.provider = provider;
        this.task = task;
        this.description = description;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public Provider getProvider() { return provider; }
    public String getTask() { return task; }
    public String getDescription() { return description; }
}
