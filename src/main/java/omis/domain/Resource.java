package omis.domain;

import omis.domain.Statuses.ResourceStatus;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "resources")
public class Resource {
    @Id
    private UUID id = UUID.randomUUID();
    @ManyToOne(optional = false) @JoinColumn(name = "owner_id")
    private UserAccount owner;
    @ManyToOne(optional = false) @JoinColumn(name = "model_id")
    private AiModel model;
    @Column(name = "available_units", nullable = false)
    private int availableUnits;
    @Convert(converter = ResourceStatus.JpaConverter.class) @Column(name = "resource_status", nullable = false)
    private ResourceStatus status;

    protected Resource() {}

    public Resource(UserAccount owner, AiModel model, int units, boolean allowed) {
        this.owner = owner;
        this.model = model;
        this.availableUnits = units;
        this.status = allowed ? ResourceStatus.AVAILABLE : ResourceStatus.PROHIBITED;
    }

    public boolean hasAvailableUnits(int units) {
        return status == ResourceStatus.AVAILABLE && units > 0 && availableUnits >= units;
    }

    public void reserve(int units) {
        if (!hasAvailableUnits(units)) throw new ScenarioException("Недостаточно доступного объёма ресурса.");
        availableUnits -= units;
    }

    public void release(int units) {
        availableUnits += units;
    }

    public UUID getId() { return id; }
    public UserAccount getOwner() { return owner; }
    public AiModel getModel() { return model; }
    public int getAvailableUnits() { return availableUnits; }
    public ResourceStatus getStatus() { return status; }
}
