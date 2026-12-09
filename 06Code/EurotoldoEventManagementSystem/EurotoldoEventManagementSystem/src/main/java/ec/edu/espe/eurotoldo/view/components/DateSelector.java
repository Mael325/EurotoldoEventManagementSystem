package ec.edu.espe.eurotoldo.view.components;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JSpinner;
import javax.swing.SwingConstants;
import javax.swing.SpinnerDateModel;
import javax.swing.text.DateFormatter;

/**
 *
 * @author Juan Alvarez, MosQ, @ESPE
 */

public class DateSelector extends JPanel {

    private final SpinnerDateModel model;
    private final JSpinner spinner;
    private final JButton calendarButton;
    private LocalDate minimumDate;

    public DateSelector() {
        setLayout(new BorderLayout());
        setOpaque(false);

        Date initialDate = truncateTime(new Date());
        this.model = new SpinnerDateModel(initialDate, null, null, Calendar.DAY_OF_MONTH);
        this.spinner = new JSpinner(model);
        this.calendarButton = new JButton("▾");

        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "dd/MM/yyyy");
        JFormattedTextField textField = editor.getTextField();
        if (textField.getFormatter() instanceof DateFormatter formatter) {
            formatter.setAllowsInvalid(false);
            formatter.setOverwriteMode(true);
        }
        spinner.setEditor(editor);
        add(spinner, BorderLayout.CENTER);

        calendarButton.setToolTipText("Abrir calendario");
        calendarButton.setFocusable(false);
        calendarButton.setPreferredSize(new Dimension(34, 28));
        calendarButton.addActionListener(event -> showCalendar());
        add(calendarButton, BorderLayout.EAST);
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
        minimumDate = minDate;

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
        calendarButton.setEnabled(enabled);
    }

    public JSpinner getSpinner() {
        return spinner;
    }

    private void showCalendar() {
        JPopupMenu popup = new JPopupMenu();
        JPanel content = new JPanel(new BorderLayout(4, 4));
        content.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        JPanel header = new JPanel(new BorderLayout(4, 4));
        JButton previous = new JButton("<");
        JButton next = new JButton(">");
        JLabel monthLabel = new JLabel("", SwingConstants.CENTER);
        JPanel days = new JPanel(new GridLayout(0, 7, 2, 2));
        YearMonth[] displayedMonth = {
            YearMonth.from(getLocalDate())
        };

        Runnable render = () -> renderMonth(
                displayedMonth[0],
                monthLabel,
                days,
                popup
        );

        previous.addActionListener(event -> {
            displayedMonth[0] = displayedMonth[0].minusMonths(1);
            render.run();
        });
        next.addActionListener(event -> {
            displayedMonth[0] = displayedMonth[0].plusMonths(1);
            render.run();
        });

        header.add(previous, BorderLayout.WEST);
        header.add(monthLabel, BorderLayout.CENTER);
        header.add(next, BorderLayout.EAST);
        content.add(header, BorderLayout.NORTH);
        content.add(days, BorderLayout.CENTER);
        popup.add(content);

        render.run();
        popup.show(this, 0, getHeight());
    }

    private void renderMonth(
            YearMonth month,
            JLabel monthLabel,
            JPanel days,
            JPopupMenu popup) {

        DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern(
                "MMMM yyyy",
                new Locale("es", "EC")
        );
        monthLabel.setText(capitalize(month.format(monthFormatter)));
        days.removeAll();

        for (String dayName : new String[]{
            "L", "M", "X", "J", "V", "S", "D"
        }) {
            JLabel label = new JLabel(dayName, SwingConstants.CENTER);
            label.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
            days.add(label);
        }

        int firstDay = month.atDay(1).getDayOfWeek().getValue();
        for (int index = 1; index < firstDay; index++) {
            days.add(new JLabel(""));
        }

        LocalDate selectedDate = getLocalDate();
        for (int day = 1; day <= month.lengthOfMonth(); day++) {
            LocalDate date = month.atDay(day);
            JButton dayButton = new JButton(String.valueOf(day));
            dayButton.setMargin(new java.awt.Insets(2, 4, 2, 4));
            dayButton.setEnabled(
                    minimumDate == null || !date.isBefore(minimumDate)
            );

            if (date.equals(selectedDate)) {
                dayButton.setBorder(
                        BorderFactory.createLineBorder(
                                new java.awt.Color(25, 118, 201),
                                2
                        )
                );
            }

            dayButton.addActionListener(event -> {
                setLocalDate(date);
                popup.setVisible(false);
            });
            days.add(dayButton);
        }

        days.revalidate();
        days.repaint();
    }

    private String capitalize(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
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
