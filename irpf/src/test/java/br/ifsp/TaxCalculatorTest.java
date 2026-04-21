package br.ifsp;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TaxCalculatorTest {

    private final TaxCalculator calculator = new TaxCalculator();

    @Nested
    @DisplayName("Functional Tests")
    class FunctionalTests {

        @Test
        @DisplayName("T1: renda abaixo da isenção retorna TAX_EXEMPT")
        void shouldReturnTaxExemptWhenIncomeBelowExemptionLimit() {
            TaxCalculator.Tax result = calculator.calculateBestTaxFormat(
                    25_000.00,
                    0.0,
                    Collections.emptyList(),
                    Collections.emptyList()
            );

            assertThat(result.amount()).isEqualTo(0.0);
            assertThat(result.type()).isEqualTo(TaxCalculator.TaxType.TAX_EXEMPT);
        }

        @Test
        @DisplayName("T2: renda exatamente no limite da isenção (27870.40) retorna TAX_EXEMPT")
        void shouldReturnTaxExemptWhenIncomeExactlyAtLimit() {
            TaxCalculator.Tax result = calculator.calculateBestTaxFormat(
                    27_870.40,
                    0.0,
                    Collections.emptyList(),
                    Collections.emptyList()
            );

            assertThat(result.amount()).isEqualTo(0.0);
            assertThat(result.type()).isEqualTo(TaxCalculator.TaxType.TAX_EXEMPT);
        }

        @Test
        @DisplayName("T3: renda alta sem deduções retorna SIMPLIFIED")
        void shouldReturnSimplifiedWhenHighIncomeWithoutDeductions() {
            TaxCalculator.Tax result = calculator.calculateBestTaxFormat(
                    100_000.00,
                    0.0,
                    Collections.emptyList(),
                    Collections.emptyList()
            );

            assertThat(result.type()).isEqualTo(TaxCalculator.TaxType.SIMPLIFIED);
            assertThat(result.amount()).isEqualTo(14_425.92);
        }

        @Test
        @DisplayName("T4: renda média com despesa alta de saúde retorna COMPLETE")
        void shouldReturnCompleteWhenHealthExpenseIsHigh() {
            TaxCalculator.Tax result = calculator.calculateBestTaxFormat(
                    50_000.00,
                    0.0,
                    Arrays.asList(20_000.00),
                    Collections.emptyList()
            );

            assertThat(result.type()).isEqualTo(TaxCalculator.TaxType.COMPLETE);
        }

        @Test
        @DisplayName("T5: renda onde os dois modelos dão o mesmo imposto retorna INDIFFERENT")
        void shouldReturnIndifferentWhenBothModelsTie() {
            TaxCalculator.Tax result = calculator.calculateBestTaxFormat(
                    84_288.93,
                    0.0,
                    Collections.emptyList(),
                    Collections.emptyList()
            );

            assertThat(result.type()).isEqualTo(TaxCalculator.TaxType.INDIFFERENT);
            assertThat(result.amount()).isEqualTo(11_283.71);
        }

        @Test
        @DisplayName("T6: healthExpenses null lança NullPointerException")
        void shouldThrowNullPointerExceptionWhenHealthExpensesIsNull() {
            assertThatThrownBy(() ->
                    calculator.calculateBestTaxFormat(30_000.00, 0.0, null, Collections.emptyList())
            ).isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("T7: annualIncome negativo lança IllegalArgumentException")
        void shouldThrowIllegalArgumentExceptionWhenIncomeIsNegative() {
            assertThatThrownBy(() ->
                    calculator.calculateBestTaxFormat(
                            -1_000.00, 0.0, Collections.emptyList(), Collections.emptyList()
                    )
            ).isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("T8: isento com paidTaxes diferente de zero lança IllegalArgumentException")
        void shouldThrowIllegalArgumentExceptionWhenExemptAndPaidTaxesNonZero() {
            assertThatThrownBy(() ->
                    calculator.calculateBestTaxFormat(
                            20_000.00, 500.00, Collections.emptyList(), Collections.emptyList()
                    )
            ).isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Structural Tests")
    class StructuralTests {

        @Test
        @DisplayName("S1: paidTaxes negativo lança IllegalArgumentException")
        void shouldThrowIllegalArgumentExceptionWhenPaidTaxesIsNegative() {
            assertThatThrownBy(() ->
                    calculator.calculateBestTaxFormat(
                            30_000.00, -100.00, Collections.emptyList(), Collections.emptyList()
                    )
            ).isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("S2: educationExpenses null lança NullPointerException")
        void shouldThrowNullPointerExceptionWhenEducationExpensesIsNull() {
            assertThatThrownBy(() ->
                    calculator.calculateBestTaxFormat(30_000.00, 0.0, Collections.emptyList(), null)
            ).isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("S3: renda na faixa 7,5% retorna COMPLETE")
        void shouldReturnCompleteForIncomeInFirstTaxableBracket() {
            TaxCalculator.Tax result = calculator.calculateBestTaxFormat(
                    30_000.00,
                    0.0,
                    Collections.emptyList(),
                    Collections.emptyList()
            );

            assertThat(result.type()).isEqualTo(TaxCalculator.TaxType.COMPLETE);
            assertThat(result.amount()).isEqualTo(159.72);
        }

        @Test
        @DisplayName("S4: elemento null em healthExpenses lança NullPointerException")
        void shouldThrowNullPointerExceptionWhenHealthExpenseElementIsNull() {
            List<Double> health = Arrays.asList(100.0, null);
            assertThatThrownBy(() ->
                    calculator.calculateBestTaxFormat(30_000.00, 0.0, health, Collections.emptyList())
            ).isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("S5: despesa de saúde negativa lança IllegalArgumentException")
        void shouldThrowIllegalArgumentExceptionWhenHealthExpenseIsNegative() {
            List<Double> health = Arrays.asList(-50.0);
            assertThatThrownBy(() ->
                    calculator.calculateBestTaxFormat(30_000.00, 0.0, health, Collections.emptyList())
            ).isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("S6: elemento null em educationExpenses lança NullPointerException")
        void shouldThrowNullPointerExceptionWhenEducationExpenseElementIsNull() {
            List<Double> edu = Arrays.asList((Double) null);
            assertThatThrownBy(() ->
                    calculator.calculateBestTaxFormat(30_000.00, 0.0, Collections.emptyList(), edu)
            ).isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("S7: despesa de educação negativa lança IllegalArgumentException")
        void shouldThrowIllegalArgumentExceptionWhenEducationExpenseIsNegative() {
            List<Double> edu = Arrays.asList(-30.0);
            assertThatThrownBy(() ->
                    calculator.calculateBestTaxFormat(30_000.00, 0.0, Collections.emptyList(), edu)
            ).isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Mutantion Tests")
    class MutantionTests {

        @Test
        @DisplayName("MU1: renda zero retorna TAX_EXEMPT")
        void shouldReturnTaxExemptWhenIncomeIsZero() {
            TaxCalculator.Tax result = calculator.calculateBestTaxFormat(
                    0.0,
                    0.0,
                    Collections.emptyList(),
                    Collections.emptyList()
            );

            assertThat(result.amount()).isEqualTo(0.0);
            assertThat(result.type()).isEqualTo(TaxCalculator.TaxType.TAX_EXEMPT);
        }

        @Test
        @DisplayName("MU2: renda alta com paidTaxes não-zero retorna SIMPLIFIED com valor correto")
        void shouldReturnSimplifiedWithCorrectValueWhenPaidTaxesNonZero() {
            TaxCalculator.Tax result = calculator.calculateBestTaxFormat(
                    100_000.00,
                    500.00,
                    Collections.emptyList(),
                    Collections.emptyList()
            );

            assertThat(result.type()).isEqualTo(TaxCalculator.TaxType.SIMPLIFIED);
            assertThat(result.amount()).isEqualTo(13_925.92);
        }

        @Test
        @DisplayName("MU3: despesa de educação acima do teto aplica cap de 3561.50")
        void shouldApplyEducationCapWhenExpenseExceedsLimit() {
            List<Double> edu = Arrays.asList(4_000.00);
            TaxCalculator.Tax result = calculator.calculateBestTaxFormat(
                    50_000.00,
                    0.0,
                    Collections.emptyList(),
                    edu
            );
            assertThat(result.type()).isEqualTo(TaxCalculator.TaxType.COMPLETE);
        }

        @Test
        @DisplayName("MU4: despesa de saúde igual a zero é aceita")
        void shouldAcceptZeroAsHealthExpense() {
            List<Double> health = Arrays.asList(0.0);
            TaxCalculator.Tax result = calculator.calculateBestTaxFormat(
                    30_000.00, 0.0, health, Collections.emptyList()
            );
            assertThat(result.type()).isEqualTo(TaxCalculator.TaxType.COMPLETE);
        }

        @Test
        @DisplayName("MU5: despesa de educação igual a zero é aceita")
        void shouldAcceptZeroAsEducationExpense() {
            List<Double> edu = Arrays.asList(0.0);
            TaxCalculator.Tax result = calculator.calculateBestTaxFormat(
                    30_000.00, 0.0, Collections.emptyList(), edu
            );
            assertThat(result.type()).isEqualTo(TaxCalculator.TaxType.COMPLETE);
        }

        @Test
        @DisplayName("MU6: paidTaxes não-zero com COMPLETE vencendo expõe subtração correta")
        void shouldSubtractPaidTaxesInCompleteCalculation() {
            List<Double> health = Arrays.asList(10_000.00);
            TaxCalculator.Tax result = calculator.calculateBestTaxFormat(
                    50_000.00, 1_000.00, health, Collections.emptyList()
            );
            assertThat(result.type()).isEqualTo(TaxCalculator.TaxType.COMPLETE);
            assertThat(result.amount()).isEqualTo(-8_421.65);
        }

        @Test
        @DisplayName("MU7: educação abaixo do cap usa a soma exata, não o cap")
        void shouldUseEducationSumWhenBelowCap() {
            List<Double> edu = Arrays.asList(100.00);
            TaxCalculator.Tax result = calculator.calculateBestTaxFormat(
                    50_000.00, 0.0, Collections.emptyList(), edu
            );
            assertThat(result.type()).isEqualTo(TaxCalculator.TaxType.COMPLETE);
        }

        @Test
        @DisplayName("MU8: health null com income negativo deve lançar NPE (não IAE)")
        void shouldThrowNPEWhenHealthNullEvenWithNegativeIncome() {
            assertThatThrownBy(() ->
                    calculator.calculateBestTaxFormat(-1_000.00, 0.0, null, Collections.emptyList())
            )
                    .isInstanceOf(NullPointerException.class)
                    .isNotInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Expertise Tests")
    class ExpertiseTests {

        @Test
        @DisplayName("E1: annualIncome NaN deveria lançar IllegalArgumentException")
        void shouldRejectNaNAsAnnualIncome() {
            assertThatThrownBy(() ->
                    calculator.calculateBestTaxFormat(
                            Double.NaN, 0.0, Collections.emptyList(), Collections.emptyList()
                    )
            ).isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("E2: annualIncome Infinity deveria lançar IllegalArgumentException")
        void shouldRejectInfinityAsAnnualIncome() {
            assertThatThrownBy(() ->
                    calculator.calculateBestTaxFormat(
                            Double.POSITIVE_INFINITY, 0.0,
                            Collections.emptyList(), Collections.emptyList()
                    )
            ).isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("E3: soma de educação exatamente no cap aplica o limite corretamente")
        void shouldApplyExactEducationCapWhenSumEqualsLimit() {
            List<Double> edu = Arrays.asList(1_000.00, 2_000.00, 561.50);
            TaxCalculator.Tax result = calculator.calculateBestTaxFormat(
                    50_000.00,
                    0.0,
                    Collections.emptyList(),
                    edu
            );

            assertThat(result.type()).isEqualTo(TaxCalculator.TaxType.COMPLETE);
            assertThat(result.amount()).isEqualTo(-983.15);
        }

        @Test
        @DisplayName("E4: múltiplas despesas em saúde e educação são agregadas corretamente")
        void shouldCorrectlyAggregateMultipleExpensesInBothLists() {
            List<Double> health = Arrays.asList(1_000.00, 2_000.00, 500.00);
            List<Double> edu    = Arrays.asList(1_000.00, 1_000.00, 500.00);
            TaxCalculator.Tax result = calculator.calculateBestTaxFormat(
                    60_000.00,
                    0.0,
                    health,
                    edu
            );

            assertThat(result.type()).isEqualTo(TaxCalculator.TaxType.COMPLETE);
            assertThat(result.amount()).isEqualTo(-1_182.77);
        }
    }
}