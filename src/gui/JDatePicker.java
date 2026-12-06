package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public final class JDatePicker extends JPanel {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final String[] WEEKDAYS = {"T2", "T3", "T4", "T5", "T6", "T7", "CN"};

    private final JTextField dateField = UiKit.field(10);
    private final JButton calendarButton = UiKit.secondary("▦");
    private LocalDate selectedDate = LocalDate.now();

    public JDatePicker() {
        setOpaque(false);
        setLayout(new BorderLayout(4, 0));
        dateField.setText(selectedDate.format(FORMATTER));
        calendarButton.setToolTipText("Chọn ngày");
        calendarButton.setPreferredSize(new Dimension(38, 36));
        calendarButton.addActionListener(e -> showCalendar());
        add(dateField, BorderLayout.CENTER);
        add(calendarButton, BorderLayout.EAST);
    }

    public LocalDate getDate() {
        try {
            selectedDate = LocalDate.parse(dateField.getText().trim(), FORMATTER);
            return selectedDate;
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Ngày không hợp lệ. Vui lòng nhập theo định dạng yyyy-MM-dd.");
        }
    }

    public void setDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Ngày không được để trống.");
        }
        selectedDate = date;
        dateField.setText(date.format(FORMATTER));
    }

    private void showCalendar() {
        YearMonth initialMonth = selectedDate == null ? YearMonth.now() : YearMonth.from(selectedDate);
        JPopupMenu popup = new JPopupMenu();
        JPanel calendar = new JPanel(new BorderLayout(0, 6));
        calendar.setBackground(Color.WHITE);
        calendar.setBorder(new EmptyBorder(8, 8, 8, 8));

        Runnable[] render = new Runnable[1];
        YearMonth[] displayedMonth = {initialMonth};
        render[0] = () -> {
            calendar.removeAll();

            JPanel navigation = new JPanel(new BorderLayout());
            navigation.setOpaque(false);
            JButton previous = UiKit.secondary("‹");
            JButton next = UiKit.secondary("›");
            previous.setPreferredSize(new Dimension(36, 28));
            next.setPreferredSize(new Dimension(36, 28));
            JLabel title = UiKit.bold(displayedMonth[0].getMonthValue() + "/" + displayedMonth[0].getYear());
            title.setHorizontalAlignment(SwingConstants.CENTER);
            previous.addActionListener(e -> {
                displayedMonth[0] = displayedMonth[0].minusMonths(1);
                render[0].run();
            });
            next.addActionListener(e -> {
                displayedMonth[0] = displayedMonth[0].plusMonths(1);
                render[0].run();
            });
            navigation.add(previous, BorderLayout.WEST);
            navigation.add(title, BorderLayout.CENTER);
            navigation.add(next, BorderLayout.EAST);
            calendar.add(navigation, BorderLayout.NORTH);

            JPanel days = new JPanel(new GridLayout(7, 7, 2, 2));
            days.setOpaque(false);
            for (String weekday : WEEKDAYS) {
                JLabel label = UiKit.muted(weekday);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                days.add(label);
            }

            LocalDate firstDay = displayedMonth[0].atDay(1);
            LocalDate firstCell = firstDay.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            for (int i = 0; i < 42; i++) {
                LocalDate day = firstCell.plusDays(i);
                if (!YearMonth.from(day).equals(displayedMonth[0])) {
                    days.add(new JLabel());
                    continue;
                }

                JButton dayButton = new JButton(Integer.toString(day.getDayOfMonth()));
                dayButton.setFont(UiKit.F_BASE);
                dayButton.setFocusPainted(false);
                dayButton.setBorder(BorderFactory.createEmptyBorder());
                dayButton.setOpaque(true);
                boolean selected = day.equals(selectedDate);
                dayButton.setBackground(selected ? UiKit.PRIMARY : Color.WHITE);
                dayButton.setForeground(selected ? Color.WHITE : UiKit.TEXT);
                dayButton.addActionListener(e -> {
                    setDate(day);
                    popup.setVisible(false);
                });
                days.add(dayButton);
            }
            calendar.add(days, BorderLayout.CENTER);
            calendar.revalidate();
            calendar.repaint();
            popup.pack();
        };

        popup.add(calendar);
        render[0].run();
        popup.show(calendarButton, 0, calendarButton.getHeight());
    }
}
