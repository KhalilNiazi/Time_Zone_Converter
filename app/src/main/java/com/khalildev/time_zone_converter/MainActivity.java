package com.khalildev.time_zone_converter;

import androidx.appcompat.app.AppCompatActivity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

public class MainActivity extends AppCompatActivity {

    AutoCompleteTextView autoSource, autoTarget;
    Button btnPickTime, btnConvert;
    TextView tvSelectedTime, tvResult;

    Calendar calendar;
    Date selectedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        autoSource = findViewById(R.id.autoSource);
        autoTarget = findViewById(R.id.autoTarget);
        btnPickTime = findViewById(R.id.btnPickTime);
        btnConvert = findViewById(R.id.btnConvert);
        tvSelectedTime = findViewById(R.id.tvSelectedTime);
        tvResult = findViewById(R.id.tvResult);

        calendar = Calendar.getInstance();

        String[] timeZones = TimeZone.getAvailableIDs();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, timeZones);

        autoSource.setAdapter(adapter);
        autoTarget.setAdapter(adapter);

        btnPickTime.setOnClickListener(v -> pickDateTime());

        btnConvert.setOnClickListener(v -> convertTime());
    }

    private void pickDateTime() {
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePicker = new DatePickerDialog(this, (view, year1, month1, dayOfMonth) -> {
            calendar.set(year1, month1, dayOfMonth);

            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            TimePickerDialog timePicker = new TimePickerDialog(this, (view1, hourOfDay, minute1) -> {
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                calendar.set(Calendar.MINUTE, minute1);
                selectedDate = calendar.getTime();

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
                tvSelectedTime.setText("Selected Time: " + sdf.format(selectedDate));

            }, hour, minute, true);

            timePicker.show();

        }, year, month, day);

        datePicker.show();
    }

    private void convertTime() {
        if (selectedDate == null) {
            tvResult.setText("Please select a date & time first!");
            return;
        }

        String sourceZoneId = autoSource.getText().toString();
        String targetZoneId = autoTarget.getText().toString();

        if (sourceZoneId.isEmpty() || targetZoneId.isEmpty()) {
            tvResult.setText("Please select both time zones!");
            return;
        }

        try {
            Calendar sourceCal = Calendar.getInstance();
            sourceCal.setTime(selectedDate);
            sourceCal.setTimeZone(TimeZone.getTimeZone(sourceZoneId));

            long timeInMillis = sourceCal.getTimeInMillis();

            Calendar targetCal = Calendar.getInstance();
            targetCal.setTimeInMillis(timeInMillis);
            targetCal.setTimeZone(TimeZone.getTimeZone(targetZoneId));

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm a");
            sdf.setTimeZone(TimeZone.getTimeZone(targetZoneId));

            String convertedTime = sdf.format(targetCal.getTime());
            tvResult.setText("Converted Time: " + convertedTime + " (" + targetZoneId + ")");

        } catch (Exception e) {
            tvResult.setText("Conversion Error: " + e.getMessage());
        }
    }

}
