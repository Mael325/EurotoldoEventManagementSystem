package ec.edu.espe.eurotoldo.view.components;

import java.awt.BorderLayout;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import javax.swing.JFormattedTextField;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.text.DateFormatter;

/**
 *
 * @author Juan Alvarez, MosQ, @ESPE
 */

public class DateSelector extends JPanel {

    private final SpinnerDateModel model;
    private final JSpinner spinner;

    public DateSelector() {
        setLayout(new BorderLayout());
        setOpaque(false);

        Date initialDate = truncateTime(new Date());
        this.model = new SpinnerDateModel(initialDate, null, null, Calendar.DAY_OF_MONTH);
        this.spinner = new JSpinner(model);

        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "dd/MM/yyyy");
        JFormattedTextField textField = editor.getTextField();
        if (textField.getFormatter() instanceof DateFormatter formatter) {
            formatter.setAllowsInvalid(false);
            formatter.setOverwriteMode(true);
        }
        spinner.setEditor(editor);
        add(spinner, BorderLayout.CENTER);
    }

    public LocalDate getLocalDate() {
        try {
            spinner.commitEdit();
        } catch (ParseException ignored) {
        }
        Date value = (Date) spinner.getValue();
        return value.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public void setLocalDate(LocalDate localDate) {
        if (localDate == null) {
            localDate = LocalDate.now();
        }
        Date date = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        spinner.setValue(date);
    }

    public void setMinDate(LocalDate minDate) {
        if (minDate == null) {
            model.setStart(null);
            return;
        }
        Date min = Date.from(minDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        model.setStart(min);
        if (getLocalDate().isBefore(minDate)) {
            setLocalDate(minDate);
        }
    }

    public void addDateChangeListener(Runnable listener) {
        spinner.addChangeListener(e -> listener.run());
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        spinner.setEnabled(enabled);
    }

    public JSpinner getSpinner() {
        return spinner;
    }

    private Date truncateTime(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }
}