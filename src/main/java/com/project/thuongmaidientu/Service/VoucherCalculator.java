package com.project.thuongmaidientu.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Set;

/**
 * Tính giảm giá của voucher - lớp THUẦN (không Spring, không JPA, không truy cập DB) nên test được
 * nhanh và dễ kiểm chứng bằng tay.
 *
 * Quy tắc phạm vi áp dụng:
 *  - Voucher không chọn sản phẩm lẫn danh mục nào  -> áp dụng cho TOÀN BỘ giỏ hàng.
 *  - Voucher có chọn sản phẩm và/hoặc danh mục     -> chỉ tính trên các dòng hàng thuộc danh sách đó
 *    (sản phẩm nằm trong danh sách sản phẩm HOẶC thuộc một danh mục trong danh sách danh mục).
 * Mức giảm luôn tính trên "giá khách thực trả" (đã trừ khuyến mãi sẵn có của sản phẩm).
 */
public final class VoucherCalculator {

    public static final String PERCENT = "PERCENT";
    public static final String FIXED = "FIXED";

    private VoucherCalculator() { }

    /** Một dòng hàng trong giỏ: chỉ giữ những thông tin cần cho việc tính giảm giá. */
    public record Line(Long productId, Long categoryId, BigDecimal unitPrice, int quantity) {
        public BigDecimal subtotal() {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }

    public static boolean isWholeOrder(Set<Long> productIds, Set<Long> categoryIds) {
        return isEmpty(productIds) && isEmpty(categoryIds);
    }

    public static boolean appliesTo(Set<Long> productIds, Set<Long> categoryIds, Line line) {
        if (isWholeOrder(productIds, categoryIds)) return true;
        if (!isEmpty(productIds) && line.productId() != null && productIds.contains(line.productId())) return true;
        return !isEmpty(categoryIds) && line.categoryId() != null && categoryIds.contains(line.categoryId());
    }

    /** Tổng tiền của những dòng hàng mà voucher được phép áp dụng. */
    public static BigDecimal eligibleSubtotal(Set<Long> productIds, Set<Long> categoryIds, List<Line> lines) {
        BigDecimal total = BigDecimal.ZERO;
        for (Line line : lines) {
            if (appliesTo(productIds, categoryIds, line)) total = total.add(line.subtotal());
        }
        return total;
    }

    /**
     * Số tiền được giảm. PERCENT: eligible x value / 100 (làm tròn VND, bị chặn bởi maxDiscount nếu có).
     * FIXED: trừ thẳng value. Kết quả không bao giờ âm và không vượt quá phần tiền được áp dụng.
     */
    public static BigDecimal discount(String type, BigDecimal value, BigDecimal maxDiscount, BigDecimal eligible) {
        if (eligible == null || value == null || eligible.signum() <= 0 || value.signum() <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal result;
        if (PERCENT.equals(type)) {
            result = eligible.multiply(value).divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
            if (maxDiscount != null && maxDiscount.signum() > 0 && result.compareTo(maxDiscount) > 0) {
                result = maxDiscount;
            }
        } else {
            result = value;
        }
        result = result.setScale(0, RoundingMode.HALF_UP);
        return result.min(eligible.setScale(0, RoundingMode.HALF_UP)).max(BigDecimal.ZERO);
    }

    private static boolean isEmpty(Set<Long> values) {
        return values == null || values.isEmpty();
    }
}