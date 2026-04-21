package br.ifsp;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class TaxCalculator {

    enum TaxType {COMPLETE, SIMPLIFIED, TAX_EXEMPT, INDIFFERENT}

    public record Tax(double amount, TaxType type) { }

    public Tax calculateBestTaxFormat(
            double annualIncome,
            double paidTaxes,
            List<Double> healthExpenses,

            List<Double> educationExpenses) {

        if (healthExpenses == null || educationExpenses == null)
            throw new NullPointerException();
        if (annualIncome < 0 || paidTaxes < 0)
            throw new IllegalArgumentException();

        if (annualIncome <= 27_870.40) {
            if (paidTaxes != 0)
                throw new IllegalArgumentException();
            return new Tax(0, TaxType.TAX_EXEMPT);
        }

        double simplified = (annualIncome - 27_870.40) * 0.2 - paidTaxes;
        double complete = taxOfCompleteDeclaration(annualIncome, paidTaxes);

        for (int i = 0; i < healthExpenses.size(); i++) {
            final Double expense = healthExpenses.get(i);
            if(expense == null)
                throw new NullPointerException();
            if(expense < 0)
                throw new IllegalArgumentException();

            complete -= expense;
        }

        double totalInEducation = 0;
        for (int i = 0; i < educationExpenses.size(); i++) {
            final Double expense = educationExpenses.get(i);
            if(expense == null)
                throw new NullPointerException();
            if(expense < 0)
                throw new IllegalArgumentException();

            totalInEducation += expense;
        }

        complete -= Math.min(totalInEducation, 3_561.50);

        TaxType type;

        simplified = roundToCents(simplified);
        complete = roundToCents(complete);

        if (simplified > complete) type = TaxType.COMPLETE;
        else if (simplified < complete) type = TaxType.SIMPLIFIED;
        else type = TaxType.INDIFFERENT;

        return new Tax(Math.min(simplified, complete), type);
    }

    private static double taxOfCompleteDeclaration(double annualIncome, double paidTaxes) {
        double remainingAmount = annualIncome;
        double taxToPay = 0;

        if (remainingAmount > 64_259.59) {
            taxToPay += (remainingAmount - 64_259.59) * 0.275;
            remainingAmount = 64_259.59;
        }

        if (remainingAmount > 50_148.25) {
            taxToPay += (remainingAmount - 50_148.25) * 0.225;
            remainingAmount = 50_148.25;
        }

        if (remainingAmount > 37_751.55) {
            taxToPay += (remainingAmount - 37_751.55) * 0.15;
            remainingAmount = 37_751.55;
        }

        taxToPay += (remainingAmount - 27_870.40) * 0.075;
        return taxToPay - paidTaxes;
    }

    private static double roundToCents(double realValue) {
        return BigDecimal.valueOf(realValue).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
