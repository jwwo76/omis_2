package omis.storage;

import omis.domain.AccessOrder;
import omis.domain.ModelRequest;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class RequestRepository {
    private final Data.Requests data;

    public RequestRepository(Data.Requests data) {
        this.data = data;
    }

    public void save(ModelRequest request) {
        data.save(request);
    }

    public void saveRequest(AccessOrder order, String text, String answer, int usage) {
        save(new ModelRequest(order, text, answer, usage));
    }

    public List<ModelRequest> history(AccessOrder order) {
        return data.findByOrder(order.getId());
    }
}
