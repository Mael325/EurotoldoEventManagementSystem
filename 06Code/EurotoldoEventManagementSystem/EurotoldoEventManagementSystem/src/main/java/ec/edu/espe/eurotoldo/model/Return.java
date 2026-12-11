package ec.edu.espe.eurotoldo.model;

import java.time.LocalDate;
import lombok.Getter;
import lombok.ToString;

/**
 *
 * @author Juan Alvarez, Anthony Arévalo, Dylan Cumbajin, MosQ, @ESPE
 */
@Getter
@ToString
public class Return {

    private int id;
    private Dispatch dispatch;
    private int returnedQuantity;
    private int damagedQuantity;
    private LocalDate returnDate;
    private User responsibleUser;

    public Return(int id,
            Dispatch dispatch,
            int returnedQuantity,
            int damagedQuantity,
            LocalDate returnDate,
            User responsibleUser) {
        setId(id);
        setDispatch(dispatch);
        setReturnedQuantity(returnedQuantity);
        setDamagedQuantity(damagedQuantity);
        setReturnDate(returnDate);
        setResponsibleUser(responsibleUser);
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("The ID cannot be negative.");
        }
        this.id = id;
    }

    public void setDispatch(Dispatch dispatch) {
        if (dispatch == null || returnedQuantity > dispatch.getQuantity()
                || (returnDate != null && returnDate.isBefore(dispatch.getDispatchDate()))) {
            throw new IllegalArgumentException("The dispatch is incompatible with this return.");
        }
        this.dispatch = dispatch;
    }

    public void setReturnedQuantity(int returnedQuantity) {
        if (returnedQuantity < damagedQuantity || returnedQuantity > dispatch.getQuantity()) {
            throw new IllegalArgumentException("Returned quantity must cover damage and cannot exceed the dispatch.");
        }
        this.returnedQuantity = returnedQuantity;
    }

    public void setDamagedQuantity(int damagedQuantity) {
        if (damagedQuantity < 0 || damagedQuantity > returnedQuantity) {
            throw new IllegalArgumentException("Damage must be between zero and the returned quantity.");
        }
        this.damagedQuantity = damagedQuantity;
    }

    public void setReturnDate(LocalDate returnDate) {
        if (returnDate == null || returnDate.isBefore(dispatch.getDispatchDate())) {
            throw new IllegalArgumentException("Return date cannot be missing or precede dispatch.");
        }
        this.returnDate = returnDate;
    }

    public void setResponsibleUser(User responsibleUser) {
        if (responsibleUser == null) {
            throw new IllegalArgumentException("A responsible user is required.");
        }
        this.responsibleUser = responsibleUser;
    }
}
