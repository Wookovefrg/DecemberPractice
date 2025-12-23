package com.example.app.util;

/**
 * Класс для расчета линейной регрессии и прогнозирования
 */
public class ForecastCalculator {
    
    /**
     * Рассчитывает коэффициенты линейной регрессии y = a*x + b
     * @param x массив значений x (номера месяцев: 1, 2, 3, ...)
     * @param y массив значений y (выручка)
     * @return массив из двух элементов: [a, b]
     */
    public static double[] calculateLinearRegression(double[] x, double[] y) {
        if (x.length != y.length) {
            throw new IllegalArgumentException("Массивы x и y должны иметь одинаковую длину");
        }
        
        int n = x.length;
        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
        
        for (int i = 0; i < n; i++) {
            sumX += x[i];
            sumY += y[i];
            sumXY += x[i] * y[i];
            sumX2 += x[i] * x[i];
        }
        
        double a = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX * sumX);
        double b = (sumY - a * sumX) / n;
        
        return new double[]{a, b};
    }
    
    /**
     * Рассчитывает прогнозируемое значение по линейной модели
     * @param x значение аргумента
     * @param a коэффициент наклона
     * @param b коэффициент сдвига
     * @return прогнозируемое значение y
     */
    public static double predict(double x, double a, double b) {
        return a * x + b;
    }
    
    /**
     * Рассчитывает погрешность аппроксимации в процентах
     * @param actual фактическое значение
     * @param predicted прогнозируемое значение
     * @return погрешность в процентах
     */
    public static double calculateError(double actual, double predicted) {
        if (actual == 0) {
            return 0;
        }
        return Math.abs((actual - predicted) / actual) * 100;
    }
    
    /**
     * Находит максимальную погрешность аппроксимации
     * @param actual массив фактических значений
     * @param predicted массив прогнозируемых значений
     * @return максимальная погрешность в процентах
     */
    public static double findMaxError(double[] actual, double[] predicted) {
        if (actual.length != predicted.length) {
            throw new IllegalArgumentException("Массивы должны иметь одинаковую длину");
        }
        
        double maxError = 0;
        for (int i = 0; i < actual.length; i++) {
            double error = calculateError(actual[i], predicted[i]);
            if (error > maxError) {
                maxError = error;
            }
        }
        return maxError;
    }
}




