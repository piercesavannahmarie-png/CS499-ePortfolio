package com.example.myweightjourney_savannahpierce;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import androidx.core.content.ContextCompat;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;

/**
 * Custom chart component for displaying historical weight trends.
 *
 * Separates visualization responsibilities from the activity
 * and database layers of the application.
 */
public class WeightTrendView extends View {

    private final Paint paint =
            new Paint(Paint.ANTI_ALIAS_FLAG);

    private final List<ChartPoint> points =
            new ArrayList<>();

    private final DateTimeFormatter inputFormatter =
            DateTimeFormatter.ofPattern(
                    "MM/dd/uuuu",
                    Locale.US
            ).withResolverStyle(ResolverStyle.STRICT);

    private final DateTimeFormatter labelFormatter =
            DateTimeFormatter.ofPattern(
                    "MMM d",
                    Locale.US
            );

    private int primaryColor;
    private int accentColor;
    private int textColor;
    private int gridColor;
    private int backgroundColor;

    /**
     * Represents a validated weight measurement.
     */
    private static class ChartPoint {

        final LocalDate date;
        final double weight;

        ChartPoint(LocalDate date, double weight) {
            this.date = date;
            this.weight = weight;
        }
    }

    public WeightTrendView(Context context) {
        super(context);
        initialize();
    }

    public WeightTrendView(
            Context context,
            AttributeSet attrs
    ) {
        super(context, attrs);
        initialize();
    }

    public WeightTrendView(
            Context context,
            AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        initialize();
    }

    /**
     * Reuse the application's existing color resources.
     */
    private void initialize() {

        primaryColor = ContextCompat.getColor(
                getContext(),
                R.color.primary_blue
        );

        accentColor = ContextCompat.getColor(
                getContext(),
                R.color.accent_purple
        );

        textColor = ContextCompat.getColor(
                getContext(),
                R.color.dark_text
        );

        gridColor = ContextCompat.getColor(
                getContext(),
                R.color.light_blue
        );

        backgroundColor = ContextCompat.getColor(
                getContext(),
                R.color.white
        );

        setContentDescription(
                "Weight trend chart. No weight entries yet."
        );
    }

    /**
     * Accept weight records from the activity.
     *
     * TreeMap maintains chronological ordering.
     * Because database records are returned newest-first
     * for matching dates, putIfAbsent preserves the
     * most recently inserted valid entry for each date.
     */
    public void setEntries(
            List<WeightProgressCalculator.WeightEntry> entries
    ) {

        points.clear();

        TreeMap<LocalDate, ChartPoint> orderedPoints =
                new TreeMap<>();

        if (entries != null) {

            for (WeightProgressCalculator.WeightEntry entry
                    : entries) {

                if (entry == null
                        || entry.date == null
                        || !Double.isFinite(entry.weight)
                        || entry.weight <= 0
                        || entry.weight > 1500) {

                    continue;
                }

                try {

                    LocalDate date = LocalDate.parse(
                            entry.date,
                            inputFormatter
                    );

                    if (date.getYear() < 1) {
                        continue;
                    }

                    orderedPoints.putIfAbsent(
                            date,
                            new ChartPoint(
                                    date,
                                    entry.weight
                            )
                    );

                } catch (java.time.DateTimeException exception) {

                    // Ignore invalid historical records.
                }
            }
        }

        points.addAll(orderedPoints.values());

        updateAccessibilityDescription();

        // Request a redraw whenever the data changes.
        invalidate();
    }

    /**
     * Provide a readable summary for accessibility tools.
     */
    private void updateAccessibilityDescription() {

        if (points.isEmpty()) {

            setContentDescription(
                    "Weight trend chart. No weight entries yet."
            );

            return;
        }

        ChartPoint first = points.get(0);
        ChartPoint last = points.get(points.size() - 1);

        setContentDescription(
                String.format(
                        Locale.US,
                        "Weight trend chart with %d recorded dates. "
                                + "Starting weight %.1f pounds. "
                                + "Latest weight %.1f pounds. "
                                + "Total change %.1f pounds.",
                        points.size(),
                        first.weight,
                        last.weight,
                        last.weight - first.weight
                )
        );
    }

    /**
     * Convert density-independent pixels to screen pixels.
     */
    private float dp(float value) {

        return value * getResources()
                .getDisplayMetrics().density;
    }

    /**
     * Convert scalable text units to screen pixels.
     */
    private float sp(float value) {

        return android.util.TypedValue.applyDimension(
                android.util.TypedValue.COMPLEX_UNIT_SP,
                value,
                getResources().getDisplayMetrics()
        );
    }

    @Override
    protected void onDraw(Canvas canvas) {

        super.onDraw(canvas);

        canvas.drawColor(backgroundColor);

        float width = getWidth();
        float height = getHeight();

        if (width <= 0 || height <= 0) {
            return;
        }

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(textColor);
        paint.setTextSize(sp(12));

        // Display an informative message for empty records.
        if (points.isEmpty()) {

            paint.setTextAlign(Paint.Align.CENTER);

            canvas.drawText(
                    "No weight entries yet.",
                    width / 2,
                    height / 2 - dp(8),
                    paint
            );

            canvas.drawText(
                    "Add an entry to see your trend.",
                    width / 2,
                    height / 2 + dp(16),
                    paint
            );

            return;
        }

        double minimumWeight = Double.POSITIVE_INFINITY;
        double maximumWeight = Double.NEGATIVE_INFINITY;

        // Determine the range of recorded weights.
        for (ChartPoint point : points) {

            minimumWeight = Math.min(
                    minimumWeight,
                    point.weight
            );

            maximumWeight = Math.max(
                    maximumWeight,
                    point.weight
            );
        }

        // Add padding and prevent division by zero.
        double weightRange =
                maximumWeight - minimumWeight;

        double rangePadding =
                Math.max(2.0, weightRange * 0.10);

        double lowerBound =
                Math.max(0, minimumWeight - rangePadding);

        double upperBound =
                maximumWeight + rangePadding;

        double chartRange =
                upperBound - lowerBound;

        paint.setTextSize(sp(11));

        float labelWidth = Math.max(
                paint.measureText(String.format(
                        Locale.US, "%.1f", lowerBound)),
                paint.measureText(String.format(
                        Locale.US, "%.1f", upperBound))
        );

        float left = Math.max(dp(52), labelWidth + dp(18));
        float right = width - dp(24);
        float top = dp(32);
        float bottom = height - dp(48);

        float chartWidth = right - left;
        float chartHeight = bottom - top;

        if (chartWidth <= 0 || chartHeight <= 0) {
            return;
        }

        // Draw the weight unit label.
        paint.setColor(textColor);
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTextSize(sp(11));

        canvas.drawText(
                "Weight (lbs)",
                dp(12),
                dp(18),
                paint
        );

        // Draw horizontal grid lines and weight labels.
        int gridIntervals = 4;

        for (int i = 0; i <= gridIntervals; i++) {

            float fraction =
                    (float) i / gridIntervals;

            float y =
                    bottom - fraction * chartHeight;

            double weightLabel =
                    lowerBound + fraction * chartRange;

            paint.setColor(gridColor);
            paint.setStrokeWidth(dp(1));

            canvas.drawLine(
                    left,
                    y,
                    right,
                    y,
                    paint
            );

            paint.setColor(textColor);
            paint.setTextAlign(Paint.Align.RIGHT);

            canvas.drawText(
                    String.format(
                            Locale.US,
                            "%.1f",
                            weightLabel
                    ),
                    left - dp(8),
                    y + dp(4),
                    paint
            );
        }

        // Draw chart axes.
        paint.setColor(primaryColor);
        paint.setStrokeWidth(dp(1.5f));

        canvas.drawLine(
                left, top, left, bottom, paint
        );

        canvas.drawLine(
                left, bottom, right, bottom, paint
        );

        long firstDay =
                points.get(0).date.toEpochDay();

        long lastDay =
                points.get(points.size() - 1)
                        .date.toEpochDay();

        long dayRange = lastDay - firstDay;

        Path linePath = new Path();

        // Draw the chronological weight trend.
        for (int i = 0; i < points.size(); i++) {

            ChartPoint point = points.get(i);

            float x = calculateX(
                    point,
                    firstDay,
                    dayRange,
                    left,
                    chartWidth
            );

            float y = calculateY(
                    point.weight,
                    lowerBound,
                    chartRange,
                    bottom,
                    chartHeight
            );

            if (i == 0) {
                linePath.moveTo(x, y);
            } else {
                linePath.lineTo(x, y);
            }
        }

        paint.setColor(accentColor);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2.5f));
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeCap(Paint.Cap.ROUND);

        canvas.drawPath(linePath, paint);

        // Draw an individual marker for every plotted date.
        paint.setStyle(Paint.Style.FILL);

        for (ChartPoint point : points) {

            float x = calculateX(
                    point,
                    firstDay,
                    dayRange,
                    left,
                    chartWidth
            );

            float y = calculateY(
                    point.weight,
                    lowerBound,
                    chartRange,
                    bottom,
                    chartHeight
            );

            paint.setColor(backgroundColor);

            canvas.drawCircle(
                    x, y, dp(5), paint
            );

            paint.setColor(accentColor);

            canvas.drawCircle(
                    x, y, dp(3.5f), paint
            );
        }

        // Draw date labels below the horizontal axis.
        paint.setColor(textColor);
        paint.setTextSize(sp(11));

        if (dayRange == 0) {

            paint.setTextAlign(Paint.Align.CENTER);

            canvas.drawText(
                    points.get(0).date.format(labelFormatter),
                    left + chartWidth / 2,
                    bottom + dp(20),
                    paint
            );

        } else {

            String firstLabel =
                    points.get(0).date.format(labelFormatter);

            String lastLabel =
                    points.get(points.size() - 1)
                            .date.format(labelFormatter);

            // Include years when records span multiple years.
            if (points.get(0).date.getYear()
                    != points.get(points.size() - 1)
                    .date.getYear()) {

                DateTimeFormatter yearFormatter =
                        DateTimeFormatter.ofPattern(
                                "MMM d, yy",
                                Locale.US
                        );

                firstLabel = points.get(0)
                        .date.format(yearFormatter);

                lastLabel = points.get(points.size() - 1)
                        .date.format(yearFormatter);
            }

            paint.setTextAlign(Paint.Align.LEFT);

            canvas.drawText(
                    firstLabel,
                    left,
                    bottom + dp(20),
                    paint
            );

            paint.setTextAlign(Paint.Align.RIGHT);

            canvas.drawText(
                    lastLabel,
                    right,
                    bottom + dp(20),
                    paint
            );

            // Add a middle date when there is enough space.
            LocalDate middleDate =
                    LocalDate.ofEpochDay(
                            firstDay + dayRange / 2
                    );

            String middleLabel =
                    middleDate.format(labelFormatter);

            float middleX = left + (float) (
                    (double) (middleDate.toEpochDay() - firstDay)
                            / dayRange
            ) * chartWidth;

            float halfLabel =
                    paint.measureText(middleLabel) / 2;

            if (dayRange > 1
                    && middleX - halfLabel
                    > left + paint.measureText(firstLabel) + dp(8)
                    && middleX + halfLabel
                    < right - paint.measureText(lastLabel) - dp(8)) {

                paint.setTextAlign(Paint.Align.CENTER);

                canvas.drawText(
                        middleLabel,
                        middleX,
                        bottom + dp(20),
                        paint
                );
            }
        }

        paint.setTextAlign(Paint.Align.CENTER);

        canvas.drawText(
                "Date",
                left + chartWidth / 2,
                bottom + dp(38),
                paint
        );
    }

    /**
     * Calculate horizontal position using elapsed days.
     */
    private float calculateX(
            ChartPoint point,
            long firstDay,
            long dayRange,
            float left,
            float chartWidth
    ) {

        if (dayRange == 0) {
            return left + chartWidth / 2;
        }

        double fraction =
                (double) (
                        point.date.toEpochDay() - firstDay
                ) / dayRange;

        return left + (float) (
                fraction * chartWidth
        );
    }

    /**
     * Convert a recorded weight to a vertical coordinate.
     */
    private float calculateY(
            double weight,
            double lowerBound,
            double chartRange,
            float bottom,
            float chartHeight
    ) {

        double fraction =
                (weight - lowerBound) / chartRange;

        return bottom - (float) (
                fraction * chartHeight
        );
    }
}