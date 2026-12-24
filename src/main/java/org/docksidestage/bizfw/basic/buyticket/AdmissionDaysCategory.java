package org.docksidestage.bizfw.basic.buyticket;

/**
 * 入園可能日数を表すカテゴリ
 * @author sato
 */

public enum AdmissionDaysCategory {
    ONE_DAY(1), TWO_DAY(2), FOUR_DAY(4);

    private final int admissionDays;

    AdmissionDaysCategory(int admissionDays) {
        this.admissionDays = admissionDays;
    }

    public int getAdmissionDays() {
        return admissionDays;
    }
}
